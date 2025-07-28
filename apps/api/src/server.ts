import express from 'express';
import cors from 'cors';
import helmet from 'helmet';
import dotenv from 'dotenv';
import swaggerUi from 'swagger-ui-express';
import { logger } from '@saas-auto/logger';
import { specs } from './config/swagger';

dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(helmet());
app.use(cors());
app.use(express.json());

// Request logging middleware
app.use((req: any, res, next) => {
  const requestId = Math.random().toString(36).substr(2, 9);
  req.requestId = requestId;
  
  logger.info('Request started', {
    requestId,
    operation: 'http_request'
  }, {
    method: req.method,
    url: req.originalUrl,
    ip: req.ip
  });
  
  next();
});

// API Documentation
app.use('/api-docs', swaggerUi.serve, swaggerUi.setup(specs));

/**
 * @swagger
 * /health:
 *   get:
 *     summary: Health check endpoint
 *     tags: [Health]
 *     responses:
 *       200:
 *         description: Service is healthy
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 status:
 *                   type: string
 *                   example: ok
 *                 timestamp:
 *                   type: string
 *                   format: date-time
 *                 environment:
 *                   type: string
 *                   example: development
 */
app.get('/health', (req: any, res) => {
  logger.info('Health check requested', { requestId: req.requestId });
  
  res.json({
    status: 'ok',
    timestamp: new Date().toISOString(),
    environment: process.env.NODE_ENV || 'development',
    requestId: req.requestId
  });
});

/**
 * @swagger
 * /api/v1/status:
 *   get:
 *     summary: API status endpoint
 *     tags: [Status]
 *     responses:
 *       200:
 *         description: API status information
 *         content:
 *           application/json:
 *             schema:
 *               type: object
 *               properties:
 *                 message:
 *                   type: string
 *                   example: SaaS Auto API is running!
 *                 requestId:
 *                   type: string
 */
app.get('/api/v1/status', (req: any, res) => {
  logger.info('Status endpoint accessed', { requestId: req.requestId });
  
  res.json({ 
    message: 'SaaS Auto API is running!',
    requestId: req.requestId
  });
});

// Error handling
app.use((error: Error, req: any, res: any, next: any) => {
  logger.error('Request failed', error, { requestId: req.requestId });
  
  res.status(500).json({
    error: 'Internal server error',
    requestId: req.requestId
  });
});

app.listen(PORT, () => {
  logger.info('Server started', {}, { 
    port: PORT, 
    environment: process.env.NODE_ENV,
    docs: `http://localhost:${PORT}/api-docs`
  });
  console.log(`🚀 Server running on port ${PORT}`);
  console.log(`📚 API Docs: http://localhost:${PORT}/api-docs`);
});

// Metrics endpoint
app.get('/metrics', async (req: any, res) => {
  res.set('Content-Type', 'text/plain');
  res.end(await require('@saas-auto/monitoring').getMetrics());
});
