import { ExceptionFilter, Catch, ArgumentsHost, HttpException, HttpStatus, Logger } from '@nestjs/common';
import { Request, Response } from 'express';

@Catch()
export class AllExceptionsFilter implements ExceptionFilter {
  private readonly logger = new Logger(AllExceptionsFilter.name);

  catch(exception: unknown, host: ArgumentsHost) {
    const ctx = host.switchToHttp();
    const response = ctx.getResponse<Response>();
    const request = ctx.getRequest<Request>();

    const status =
      exception instanceof HttpException
        ? exception.getStatus()
        : HttpStatus.INTERNAL_SERVER_ERROR;

    const exceptionResponse =
      exception instanceof HttpException
        ? exception.getResponse()
        : 'Internal server error';

    const message =
      status >= 500 && process.env.NODE_ENV === 'production'
        ? 'Internal server error'
        : typeof exceptionResponse === 'object' && exceptionResponse !== null && 'message' in exceptionResponse
          ? (exceptionResponse as { message: unknown }).message
          : exceptionResponse;

    const correlationId = response.getHeader('x-correlation-id');

    const errorDetails = {
      statusCode: status,
      timestamp: new Date().toISOString(),
      path: request.url,
      method: request.method,
      correlationId: correlationId ?? undefined,
      message,
    };

    if (status >= 500) {
      this.logger.error(
        `[${correlationId ?? '-'}] [${request.method}] ${request.url} - Status ${status} - Error: ${(exception as Error)?.message || exception}`,
      );
    } else {
      this.logger.warn(
        `[${correlationId ?? '-'}] [${request.method}] ${request.url} - Status ${status} - Message: ${JSON.stringify(message)}`,
      );
    }

    response.status(status).json(errorDetails);
  }
}
