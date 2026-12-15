# Stage 1 - Build Angular

FROM node:24-alpine AS build

WORKDIR /app

COPY package.json package-lock.json ./

RUN npm ci

COPY . .

RUN npm run build


# Stage 2 - Nginx

FROM nginx:stable-alpine

COPY --from=build \
    /app/dist/logisticsflow-web/browser \
    /usr/share/nginx/html

COPY nginx.conf.template \
    /etc/nginx/templates/default.conf.template

ENV NGINX_ENVSUBST_FILTER="^(API_HOST|KEYCLOAK_URL)$"

EXPOSE 80