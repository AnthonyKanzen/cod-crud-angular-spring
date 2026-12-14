import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { delay, catchError, throwError } from 'rxjs';
import { Beginning } from '../models/beginning';

@Injectable({
  providedIn: 'root'
})
export class BeginningService {
  private readonly API = '/api/courses';

  constructor(private httpClient: HttpClient) {}

  list(page = 0, size = 10) {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.httpClient.get<{
      content: Beginning[];
      page: number;
      size: number;
      totalElements: number;
      totalPages: number;
    }>(this.API, { params }).pipe(
      delay(400),
      catchError(error => {
        console.error('Erro ao carregar os cursos:', error);
        return throwError(() => error);
      })
    );
  }

  save(beginning: Beginning) {
    return this.httpClient.post<Beginning>(this.API, beginning).pipe(
      catchError(error => {
        console.error('Erro ao cadastrar o curso:', error);
        return throwError(() => error);
      })
    );
  }

  findById(id: string) {
    return this.httpClient.get<Beginning>(`${this.API}/${id}`).pipe(
      catchError(error => {
        console.error('Erro ao buscar o curso:', error);
        return throwError(() => error);
      })
    );
  }

  update(id: string, beginning: Beginning) {
    return this.httpClient.put<Beginning>(
      `${this.API}/${id}`,
      beginning
    ).pipe(
      catchError(error => {
        console.error('Erro ao atualizar o curso:', error);
        return throwError(() => error);
      })
    );
  }

  delete(id: string) {
    return this.httpClient.delete(`${this.API}/${id}`).pipe(
      catchError(error => {
        console.error('Erro ao excluir o curso:', error);
        return throwError(() => error);
      })
    );
  }
}
