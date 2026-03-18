FROM node:24.3.0-alpine AS build
WORKDIR /app

ARG VITE_API_BASE_URL=http://localhost:8080/api/v1
ARG VITE_OIDC_AUTHORITY=http://localhost:9090/realms/person-app
ARG VITE_OIDC_CLIENT_ID=person-frontend
ARG VITE_OIDC_SCOPE=openid profile email

ENV VITE_API_BASE_URL=${VITE_API_BASE_URL}
ENV VITE_OIDC_AUTHORITY=${VITE_OIDC_AUTHORITY}
ENV VITE_OIDC_CLIENT_ID=${VITE_OIDC_CLIENT_ID}
ENV VITE_OIDC_SCOPE=${VITE_OIDC_SCOPE}

COPY package.json .
RUN npm install

COPY . .
RUN npm run build

FROM nginx:1.29-alpine
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
