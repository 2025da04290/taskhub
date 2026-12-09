import { Component, OnInit, inject, signal } from '@angular/core';
import { Task, TaskService, TaskStatus } from './task.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private readonly api = inject(TaskService);

  protected readonly statuses: TaskStatus[] = ['TODO', 'IN_PROGRESS', 'DONE'];
  protected readonly tasks = signal<Task[]>([]);
  protected readonly filter = signal<TaskStatus | ''>('');
  protected readonly title = signal('');
  protected readonly description = signal('');
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.api.list(this.filter() || undefined).subscribe({
      next: (rows) => {
        this.tasks.set(rows);
        this.error.set(null);
        this.loading.set(false);
      },
      error: () => this.fail('Could not load tasks. Is the API running?'),
    });
  }

  protected setFilter(value: string): void {
    this.filter.set(value as TaskStatus | '');
    this.load();
  }

  protected add(): void {
    const title = this.title().trim();
    if (!title) {
      return;
    }
    this.api.create({ title, description: this.description().trim() || null }).subscribe({
      next: () => {
        this.title.set('');
        this.description.set('');
        this.load();
      },
      error: () => this.fail('Could not create the task.'),
    });
  }

  protected setStatus(task: Task, value: string): void {
    this.api
      .update(task.id, { title: task.title, description: task.description, status: value as TaskStatus })
      .subscribe({
        next: () => this.load(),
        error: () => this.fail('Could not update the task.'),
      });
  }

  protected remove(task: Task): void {
    this.api.remove(task.id).subscribe({
      next: () => this.load(),
      error: () => this.fail('Could not delete the task.'),
    });
  }

  private fail(message: string): void {
    this.error.set(message);
    this.loading.set(false);
  }
}
