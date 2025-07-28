import { z } from 'zod';

const configSchema = z.object({
  NODE_ENV: z.enum(['development', 'staging', 'production']).default('development'),
  PORT: z.string().transform(Number).default(3000),
  DB_HOST: z.string().default('localhost'),
  DB_PORT: z.string().transform(Number).default(5432),
  DB_NAME: z.string().default('saas_auto_dev'),
  DB_USER: z.string().default('postgres'),
  DB_PASSWORD: z.string().default('devpassword'),
  REDIS_HOST: z.string().default('localhost'),
  REDIS_PORT: z.string().transform(Number).default(6379),
  JWT_SECRET: z.string().min(32).default('development-secret-key-change-in-production'),
  LOG_LEVEL: z.enum(['error', 'warn', 'info', 'debug']).default('info')
});

export type Config = z.infer<typeof configSchema>;

class ConfigManager {
  private config: Config;
  
  constructor() {
    try {
      this.config = configSchema.parse(process.env);
      console.log(`✅ Configuration loaded for ${this.config.NODE_ENV}`);
    } catch (error) {
      console.error('❌ Configuration validation failed:', error);
      process.exit(1);
    }
  }
  
  get<K extends keyof Config>(key: K): Config[K] {
    return this.config[key];
  }
  
  getAll(): Config {
    return { ...this.config };
  }
  
  isDevelopment(): boolean {
    return this.config.NODE_ENV === 'development';
  }
  
  isProduction(): boolean {
    return this.config.NODE_ENV === 'production';
  }
}

export const config = new ConfigManager();
