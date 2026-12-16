import { ValidationPipe, type INestApplication } from "@nestjs/common";
import { HttpExceptionFilter } from "./filter/http-exception.filter";

export function configureApplication(app: INestApplication) {
  // 쉼표로 여러 주소를 허용할 수 있어요. Origin에는 경로를 붙이지 않아요.
  const origins = (process.env.FRONTEND_ORIGIN || "http://localhost:3001")
    .split(",")
    .map((origin) => origin.trim().replace(/\/$/, ""));
  app.enableCors({ origin: origins });
  app.useGlobalPipes(new ValidationPipe({ whitelist: true, forbidNonWhitelisted: true, transform: true }));
  app.useGlobalFilters(new HttpExceptionFilter());
}
