# Used by docker-compose (Droplet / local). App Platform builds the UI as a static site instead.
# Build context = repository root.
FROM node:22-alpine AS build
WORKDIR /ui
COPY ui/package.json ui/package-lock.json ./
RUN npm ci
COPY ui/ .
RUN npm run build

FROM caddy:2-alpine
COPY deploy/Caddyfile /etc/caddy/Caddyfile
COPY --from=build /ui/dist/taskhub-ui/browser /srv
