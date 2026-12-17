import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, ApiFailure } from '../../core/api.service';
import { Container } from '../../core/models/api.models';
import { PageHeaderComponent } from '../../shared/page-header.component';
import { StateViewComponent } from '../../shared/state-view.component';
import { TiltDirective } from '../../shared/tilt.directive';
import { formatDate, shortId, statusKind } from '../../shared/format';

@Component({
  selector: 'app-containers-list',
  standalone: true,
  imports: [RouterLink, PageHeaderComponent, StateViewComponent, TiltDirective],
  template: `
    <app-page-header eyebrow="Docker" title="Contenedores" subtitle="Todo lo que está corriendo o detenido en este host.">
      <input
        class="field search"
        type="search"
        placeholder="Buscar por nombre o imagen…"
        [value]="query()"
        (input)="query.set($any($event.target).value)"
      />
    </app-page-header>

    <app-state-view
      [loading]="loading()"
      [error]="error()"
      [empty]="!loading() && !error() && filtered().length === 0"
      emptyText="No hay contenedores que coincidan"
      (retry)="load()"
    >
      <div class="list">
        @for (c of filtered(); track c.id) {
          <a class="row card" appTilt [routerLink]="['/containers', c.id]">
            <span class="status" [class]="kind(c.status)"></span>
            <div class="row-main">
              <div class="row-top">
                <strong class="name">{{ c.name }}</strong>
                <span class="badge" [class]="kind(c.status)">{{ c.status || 'desconocido' }}</span>
              </div>
              <p class="img mono muted">{{ c.image }}</p>
              <div class="meta">
                <span class="chip mono">{{ shortId(c.id) }}</span>
                @for (p of c.ports.slice(0, 3); track p) {
                  <span class="chip mono">{{ p }}</span>
                }
                @if (c.ports.length > 3) {
                  <span class="chip">+{{ c.ports.length - 3 }}</span>
                }
              </div>
            </div>
            <div class="row-side">
              <span class="dim small">{{ fmt(c.createdAt) }}</span>
              <span class="chev">→</span>
            </div>
            <div class="row-actions">
              @if (kind(c.status) === 'ok') {
                <!-- Botón Detener cuando el contenedor está corriendo (status ok) -->
                <button class="btn btn-small btn-stop" (click)="stopContainer(c.id)">
                  <span class="icon">⏹</span>
                  <span>Detener</span>
                </button>
              } @else if (kind(c.status) === 'warn') {
                <!-- Botón Unpause cuando el contenedor está pausado (status warn) -->
                <button class="btn btn-small btn-unpause" (click)="unpauseContainer(c.id)">
                  <span class="icon">⏸️</span>
                  <span>Despausar</span>
                </button>
              } @else {
                <!-- Botón Iniciar cuando el contenedor está detenido -->
                <button class="btn btn-small btn-start" (click)="startContainer(c.id)">
                  <span class="icon">▶</span>
                  <span>Iniciar</span>
                </button>
              }
            </div>
          </a>
        }
      </div>
    </app-state-view>
  `,
  styles: [
    `
      .search {
        max-width: 280px;
      }
      .list {
        display: flex;
        flex-direction: column;
        gap: 0.75rem;
      }
      .row {
        display: flex;
        align-items: center;
        gap: 1rem;
        padding: 1.05rem 1.25rem;
        color: var(--c-text);
        transform-style: preserve-3d;
        animation: fade-rise 0.45s var(--ease) both;
        transition: box-shadow 0.25s var(--ease);
      }
      .row:hover {
        box-shadow: var(--sh-glow);
      }
      .status {
        width: 11px;
        height: 11px;
        border-radius: 50%;
        flex: none;
      }
      .status.ok {
        background: var(--c-ok);
        box-shadow: 0 0 0 4px rgba(98, 224, 161, 0.14);
      }
      .status.warn {
        background: var(--c-warn);
        box-shadow: 0 0 0 4px rgba(243, 201, 107, 0.14);
      }
      .status.err {
        background: var(--c-err);
        box-shadow: 0 0 0 4px rgba(244, 124, 146, 0.14);
      }
      .status.idle {
        background: var(--c-text-dim);
      }
      .row-main {
        flex: 1;
        min-width: 0;
      }
      .row-top {
        display: flex;
        align-items: center;
        gap: 0.7rem;
        flex-wrap: wrap;
      }
      .name {
        font-size: 1.05rem;
      }
      .badge {
        font-size: 0.7rem;
        font-weight: 700;
        padding: 0.18rem 0.55rem;
        border-radius: var(--r-pill);
        letter-spacing: 0.02em;
      }
      .badge.ok {
        color: var(--c-ok);
        background: rgba(98, 224, 161, 0.12);
      }
      .badge.warn {
        color: var(--c-warn);
        background: rgba(243, 201, 107, 0.12);
      }
      .badge.err {
        color: var(--c-err);
        background: rgba(244, 124, 146, 0.12);
      }
      .badge.idle {
        color: var(--c-text-muted);
        background: rgba(255, 255, 255, 0.05);
      }
      .img {
        margin: 0.15rem 0 0.5rem;
        font-size: 0.82rem;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      .meta {
        display: flex;
        gap: 0.4rem;
        flex-wrap: wrap;
      }
      .row-side {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        gap: 0.4rem;
        flex: none;
      }
      .small {
        font-size: 0.74rem;
      }
      .chev {
        color: var(--c-primary);
        font-weight: 700;
        transition: transform 0.25s var(--spring);
      }
      .btn-start {
        background: rgba(98, 224, 161, 0.12);
        color: var(--c-ok);
        border: 1px solid var(--c-ok);
      }
      .btn-start:hover {
        background: var(--c-ok);
        color: var(--c-bg);
      }
      .row:hover .chev {
        transform: translateX(4px);
      }
      @media (max-width: 620px) {
        .row-side {
          display: none;
        }
        .search {
          max-width: 100%;
          width: 100%;
        }
      }
    `,
  ],
})
export class ContainersListComponent implements OnInit {
  private readonly api = inject(ApiService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly query = signal('');
  readonly containers = signal<Container[]>([]);
  startContainer(id: string): void {
    this.api.containerStart(id).subscribe({
      next: () => this.load(),
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo iniciar el contenedor.');
      },
    });
  }

  stopContainer(id: string): void {
    this.api.containerStop(id).subscribe({
      next: () => this.load(),
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo detener el contenedor.');
      },
    });
  }

  unpauseContainer(id: string): void {
    this.api.containerUnpause(id).subscribe({
      next: () => this.load(),
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo despausar el contenedor.');
      },
    });
  }

  readonly filtered = computed(() => {
    const q = this.query().trim().toLowerCase();
    const all = this.containers();
    if (!q) return all;
    return all.filter((c) => c.name?.toLowerCase().includes(q) || c.image?.toLowerCase().includes(q));
  });

  readonly kind = statusKind;
  readonly shortId = shortId;
  readonly fmt = formatDate;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.containers().subscribe({
      next: (r) => {
        this.containers.set(r.containers ?? []);
        this.loading.set(false);
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudieron cargar los contenedores.');
        this.loading.set(false);
      },
    });
  }
}
