import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiFailure, ApiService } from '../../core/api.service';
import { Container, LogEntry } from '../../core/models/api.models';
import { formatDate, statusKind } from '../../shared/format';
import { PageHeaderComponent } from '../../shared/page-header.component';
import { StateViewComponent } from '../../shared/state-view.component';

@Component({
  selector: 'app-container-detail',
  standalone: true,
  imports: [RouterLink, PageHeaderComponent, StateViewComponent],
  template: `
    <a class="back" routerLink="/containers">← Contenedores</a>

    <app-state-view [loading]="loading()" [error]="error()" (retry)="load()">
      @if (container(); as c) {
        <app-page-header [eyebrow]="'Contenedor'" [title]="c.name" [subtitle]="c.image">
          <span class="badge" [class]="kind(c.status)">{{ c.status || 'desconocido' }}</span>
        </app-page-header>

        <section class="info card">
          <div class="info-item">
            <span class="k dim">ID</span>
            <span class="v mono">{{ c.id }}</span>
          </div>
          <div class="info-item">
            <span class="k dim">Imagen</span>
            <span class="v mono">{{ c.image }}</span>
          </div>
          <div class="info-item">
            <span class="k dim">Creado</span>
            <span class="v">{{ fmt(c.createdAt) }}</span>
          </div>
          <div class="info-item">
            <span class="k dim">Puertos</span>
            <span class="v">
              @for (p of c.ports; track p) {
                <span class="chip mono">{{ p }}</span>
              } @empty {
                <span class="dim">—</span>
              }
            </span>
          </div>
          <div class="info-item">
            <span class="k dim">Redes</span>
            <span class="v">
              @for (n of c.networks; track n) {
                <span class="chip">{{ n }}</span>
              } @empty {
                <span class="dim">—</span>
              }
            </span>
          </div>
        </section>

        <section class="logs card">
          <div class="logs-head">
            <h2 class="logs-title">Logs</h2>
            <div class="logs-tools">
              <label class="tail">
                <span class="dim">Líneas</span>
                <select class="field select" [value]="tail()" (change)="onTail($any($event.target).value)">
                  @for (t of tailOptions; track t) {
                    <option [value]="t">{{ t }}</option>
                  }
                </select>
              </label>
              <button class="btn btn-ghost" (click)="loadLogs()" [disabled]="logsLoading()">
                {{ logsLoading() ? 'Cargando…' : 'Refrescar' }}
              </button>
            </div>
          </div>

          @if (logsError()) {
            <p class="err">{{ logsError() }}</p>
          } @else if (logsLoading()) {
            <div class="logs-body placeholder">Cargando logs…</div>
          } @else {
            <pre class="logs-body">@for (e of logs(); track $index) {<span class="ln"><span class="ts dim">{{ ts(e.timestamp) }}</span> {{ e.message }}
</span>}@empty {<span class="dim">Este contenedor no tiene logs.</span>}</pre>
          }
        </section>
        @if (container(); as c) {
          @if (kind(c.status) === 'ok') {
            <div class="action-bar">
              <button class="btn btn-primary" (click)="stopContainer()">
                <span class="icon">⏹</span>
                <span>Detener contenedor</span>
              </button>
            </div>
          } @else if (kind(c.status) === 'warn') {
            <div class="action-bar">
              <button class="btn btn-primary" (click)="unpauseContainer()">
                <span class="icon">⏸️</span>
                <span>Despausar contenedor</span>
              </button>
            </div>
          } @else {
            <div class="action-bar">
              <button class="btn btn-primary" (click)="startContainer()">
                <span class="icon">▶</span>
                <span>Iniciar contenedor</span>
              </button>
            </div>
          }
        }
      }
    </app-state-view>
  `,
  styles: [
    `
      .back {
        display: inline-block;
        margin-bottom: 1rem;
        font-weight: 600;
        font-size: 0.86rem;
        color: var(--c-text-muted);
        transition: color 0.2s var(--ease), transform 0.2s var(--ease);
      }
      .back:hover {
        color: var(--c-primary);
        transform: translateX(-3px);
      }
      .badge {
        font-size: 0.78rem;
        font-weight: 700;
        padding: 0.3rem 0.8rem;
        border-radius: var(--r-pill);
      }
      .badge.ok { color: var(--c-ok); background: rgba(98, 224, 161, 0.12); }
      .badge.warn { color: var(--c-warn); background: rgba(243, 201, 107, 0.12); }
      .badge.err { color: var(--c-err); background: rgba(244, 124, 146, 0.12); }
      .badge.idle { color: var(--c-text-muted); background: rgba(255, 255, 255, 0.05); }

      .info {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
        gap: 1.2rem;
        padding: 1.4rem;
        margin-bottom: 1.2rem;
      }
      .info-item {
        display: flex;
        flex-direction: column;
        gap: 0.35rem;
      }
      .k {
        font-size: 0.72rem;
        text-transform: uppercase;
        letter-spacing: 0.08em;
        font-weight: 700;
      }
      .v {
        display: flex;
        gap: 0.4rem;
        flex-wrap: wrap;
        word-break: break-all;
      }

      .logs {
        padding: 1.4rem;
      }
      .logs-head {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 1rem;
        flex-wrap: wrap;
        margin-bottom: 1rem;
      }
      .logs-title {
        font-size: 1.1rem;
      }
      .logs-tools {
        display: flex;
        align-items: center;
        gap: 0.8rem;
      }
      .tail {
        display: flex;
        align-items: center;
        gap: 0.5rem;
        font-size: 0.8rem;
      }
      .select {
        width: auto;
        padding: 0.4rem 0.7rem;
        cursor: pointer;
      }
      .logs-body {
        max-height: 420px;
        overflow: auto;
        margin: 0;
        padding: 1rem 1.1rem;
        border-radius: var(--r-md);
        background: rgba(20, 9, 24, 0.62);
        border: 1px solid var(--c-border);
        font-family: var(--font-mono);
        font-size: 0.78rem;
        line-height: 1.55;
        color: #e7d9ec;
        white-space: pre-wrap;
        word-break: break-word;
      }
      .logs-body.placeholder {
        color: var(--c-text-dim);
        font-family: var(--font);
      }
      .ln {
        display: block;
      }
      .ln:hover {
        background: rgba(194, 103, 212, 0.08);
      }
      .ts {
        user-select: none;
      }
      .err {
        color: var(--c-err);
        font-size: 0.88rem;
      }
    `,
  ],
})
export class ContainerDetailComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly container = signal<Container | null>(null);

  readonly logs = signal<LogEntry[]>([]);
  readonly logsLoading = signal(false);
  readonly logsError = signal<string | null>(null);
  readonly tail = signal(200);
  readonly tailOptions = [100, 200, 500, 1000];

  readonly kind = statusKind;
  readonly fmt = formatDate;

  private id = '';

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') ?? '';
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.container(this.id).subscribe({
      next: (c) => {
        this.container.set(c);
        this.loading.set(false);
        this.loadLogs();
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo cargar el contenedor.');
        this.loading.set(false);
      },
    });
  }

  loadLogs(): void {
    this.logsLoading.set(true);
    this.logsError.set(null);
    this.api.containerLogs(this.id, this.tail()).subscribe({
      next: (r) => {
        this.logs.set(r.entries ?? []);
        this.logsLoading.set(false);
      },
      error: (e: unknown) => {
        this.logsError.set(e instanceof ApiFailure ? e.message : 'No se pudieron cargar los logs.');
        this.logsLoading.set(false);
      },
    });
  }

  onTail(value: string): void {
    this.tail.set(Number(value));
    this.loadLogs();
  }

  startContainer(): void {
    this.api.containerStart(this.id).subscribe({
      next: () => {
        this.load();
        this.loadLogs();
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo iniciar el contenedor.');
      },
    });
  }

  stopContainer(): void {
    this.api.containerStop(this.id).subscribe({
      next: () => {
        this.load();
        this.loadLogs();
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo detener el contenedor.');
      },
    });
  }

  unpauseContainer(): void {
    this.api.containerUnpause(this.id).subscribe({
      next: () => {
        this.load();
        this.loadLogs();
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo despausar el contenedor.');
      },
    });
  }

  ts(iso: string): string {
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return '';
    return d.toLocaleTimeString('es-AR', { hour12: false });
  }
}
