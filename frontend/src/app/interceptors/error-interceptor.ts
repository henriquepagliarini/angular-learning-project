import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

export interface ApiError {
  status: number;
  message: string;
  original: HttpErrorResponse;
}

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      const serverMessage = err.error?.message;
      let message: string;

      if (err.status === 0) {
        message = 'Não foi possível conectar ao servidor.';
      } else if (err.status === 401) {
        message = serverMessage || 'Sessão expirada ou não autorizada. Faça login novamente.';
      } else if (err.status === 403) {
        message = 'Você não tem permissão para realizar esta ação.';
      } else if (err.status === 404) {
        message = serverMessage || 'Recurso não encontrado.';
      } else if (err.status >= 500) {
        message = 'Erro interno no servidor. Tente novamente mais tarde.';
      } else {
        message = serverMessage || 'Ocorreu um erro inesperado.';
      }

      const apiError: ApiError = {
        status: err.status,
        message,
        original: err,
      };

      return throwError(() => apiError);
    }),
  );
};
