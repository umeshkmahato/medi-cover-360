FROM node:20-alpine AS build
WORKDIR /app
ARG VITE_BUILD_PROFILE=prod
COPY package.json package-lock.json* ./
RUN npm install
COPY . .
RUN npm run build:${VITE_BUILD_PROFILE}

FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

