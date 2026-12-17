import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';
import {
  ApiError,
  Container,
  ContainersResponse,
  Image,
  ImagesResponse,
  LogEntriesResponse,
  Network,
  NetworksResponse,
  Volume,
  VolumesResponse,
} from './models/api.models';

const BASE = '/api/v1';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  health(): Observable<string> {
    return this.http
      .get(`${BASE}/health`, { responseType: 'text' })
      .pipe(catchError((e) => this.fail(e)));
  }

  containers(): Observable<ContainersResponse> {
    return this.http.get<ContainersResponse>(`${BASE}/containers`).pipe(catchError((e) => this.fail(e)));
  }

  container(id: string): Observable<Container> {
    return this.http.get<Container>(`${BASE}/containers/${id}`).pipe(catchError((e) => this.fail(e)));
  }

  containerLogs(id: string, tail = 200): Observable<LogEntriesResponse> {
    return this.http
      .get<LogEntriesResponse>(`${BASE}/containers/${id}/logs`, { params: { tail } })
      .pipe(catchError((e) => this.fail(e)));
  }

  containerStart(id: string): Observable<{ status: string }> {
    return this.http
      .post<{ status: string }>(`${BASE}/containers/${id}/start`, {})
      .pipe(catchError((e) => this.fail(e)));
  }

  containerStop(id: string): Observable<{ status: string }> {
    return this.http
      .post<{ status: string }>(`${BASE}/containers/${id}/stop`, {})
      .pipe(catchError((e) => this.fail(e)));
  }

  containerUnpause(id: string): Observable<{ status: string }> {
    return this.http
      .post<{ status: string }>(`${BASE}/containers/${id}/unpause`, {})
      .pipe(catchError((e) => this.fail(e)));
  }

  images(): Observable<ImagesResponse> {
    return this.http.get<ImagesResponse>(`${BASE}/images`).pipe(catchError((e) => this.fail(e)));
  }

  image(id: string): Observable<Image> {
    return this.http.get<Image>(`${BASE}/images/${id}`).pipe(catchError((e) => this.fail(e)));
  }

  networks(): Observable<NetworksResponse> {
    return this.http.get<NetworksResponse>(`${BASE}/networks`).pipe(catchError((e) => this.fail(e)));
  }

  volumes(): Observable<VolumesResponse> {
    return this.http.get<VolumesResponse>(`${BASE}/volumes`).pipe(catchError((e) => this.fail(e)));
  }

  /** Normalizes any HttpErrorResponse into a friendly message. */
  private fail(err: HttpErrorResponse) {
    const body = err.error as ApiError | null;
    const message =
      body?.message ||
      (typeof err.error === 'string' && err.error.trim()) ||
      (err.status === 0
        ? 'No se pudo contactar al backend. ¿Está corriendo en 127.0.0.1:8080?'
        : `Error ${err.status} ${err.statusText || ''}`.trim());
    return throwError(() => new ApiFailure(message, err.status));
  }
}

export class ApiFailure extends Error {
  constructor(
    message: string,
    readonly status: number,
  ) {
    super(message);
    this.name = 'ApiFailure';
  }
}
