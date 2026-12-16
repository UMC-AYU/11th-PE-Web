import { Module } from "@nestjs/common";
import { ConfigModule, ConfigService } from "@nestjs/config";
import { JwtModule, type JwtModuleOptions } from "@nestjs/jwt";
import { TypeOrmModule } from "@nestjs/typeorm";

import { ApiModule } from "./api.module";

@Module({
  imports: [
    ConfigModule.forRoot({
      isGlobal: true,
      envFilePath: process.env.NODE_ENV === "production" ? ".env.production" : ".env.local",
    }),

    JwtModule.registerAsync({
      global: true,
      imports: [ConfigModule],
      inject: [ConfigService],
      useFactory: (config: ConfigService): JwtModuleOptions => {
        const secret = config.get<string>("JWT_SECRET");
        const expiresIn = Number(
          config.get<string>("JWT_ACCESS_EXPIRATION") ?? "3600",
        );

        if (!secret?.trim()) {
          throw new Error("JWT_SECRET 설정이 필요합니다.");
        }

        if (!Number.isSafeInteger(expiresIn) || expiresIn <= 0) {
          throw new Error("JWT_ACCESS_EXPIRATION은 양의 정수(초)여야 합니다.");
        }

        return {
          secret,
          signOptions: { algorithm: "HS256", expiresIn },
          verifyOptions: { algorithms: ["HS256"] },
        };
      },
    }),

    TypeOrmModule.forRoot({
      type: "mysql",
      host: process.env.DB_HOST,
      port: Number(process.env.DB_PORT ?? 3306),
      // RDS에 접속할 때 DB_SSL=true로 설정하면 AWS 인증서 묶음으로 서버를 검증해요.
      ssl: process.env.DB_SSL === "true" ? "Amazon RDS" : undefined,
      username: process.env.DB_USER,
      password: process.env.DB_PASSWORD,
      database: process.env.DB_NAME,
      autoLoadEntities: true,
      synchronize: false,
    }),

    ApiModule,
  ],
})
export class AppModule {}
