import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, ApiFailure } from '../../core/api.service';
import { Image } from '../../core/models/api.models';
import { PageHeaderComponent } from '../../shared/page-header.component';
import { StateViewComponent } from '../../shared/state-view.component';
import { TiltDirective } from '../../shared/tilt.directive';
import { formatBytes, formatDate, shortId } from '../../shared/format';

@Component({
  selector: 'app-images-list',
  standalone: true,
  imports: [RouterLink, PageHeaderComponent, StateViewComponent, TiltDirective],
  template: `
    <app-page-header eyebrow="Docker" title="Imágenes" subtitle="Las imágenes disponibles en este host.">
      <input
        class="field search"
        type="search"
        placeholder="Buscar imagen…"
        [value]="query()"
        (input)="query.set($any($event.target).value)"
      />
    </app-page-header>

    <app-state-view
      [loading]="loading()"
      [error]="error()"
      [empty]="!loading() && !error() && filtered().length === 0"
      emptyText="No hay imágenes que coincidan"
      emptyIcon="🖼️"
      (retry)="load()"
    >
      <div class="grid">
        @for (img of filtered(); track img.id) {
          <a class="tile card" appTilt [routerLink]="['/images', img.id]">
            <div class="tile-top">
              <span class="tag">{{ img.tag || 'latest' }}</span>
              <span class="size chip mono">{{ bytes(img.size) }}</span>
            </div>
            <strong class="name">{{ img.name }}</strong>
            <span class="id mono dim">{{ sid(img.id) }}</span>
            <span class="date dim small">{{ fmt(img.createdAt) }}</span>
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
      .grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(230px, 1fr));
        gap: 1rem;
      }
      .tile {
        display: flex;
        flex-direction: column;
        gap: 0.4rem;
        padding: 1.25rem;
        color: var(--c-text);
        transform-style: preserve-3d;
        animation: fade-rise 0.45s var(--ease) both;
        transition: box-shadow 0.25s var(--ease);
      }
      .tile:hover {
        box-shadow: var(--sh-glow);
      }
      .tile-top {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 0.5rem;
        margin-bottom: 0.3rem;
      }
      .tag {
        font-size: 0.72rem;
        font-weight: 700;
        padding: 0.2rem 0.6rem;
        border-radius: var(--r-pill);
        color: var(--c-primary);
        background: var(--c-primary-dim);
        border: 1px solid var(--c-border);
      }
      .name {
        font-size: 1.15rem;
        word-break: break-word;
        line-height: 1.2;
      }
      .id {
        font-size: 0.72rem;
      }
      .date {
        margin-top: 0.2rem;
      }
      .small {
        font-size: 0.74rem;
      }
      @media (max-width: 620px) {
        .search {
          max-width: 100%;
          width: 100%;
        }
      }
    `,
  ],
})
export class ImagesListComponent implements OnInit {
  private readonly api = inject(ApiService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly query = signal('');
  readonly images = signal<Image[]>([]);

  readonly filtered = computed(() => {
    const q = this.query().trim().toLowerCase();
    const all = this.images();
    if (!q) return all;
    return all.filter((i) => i.name?.toLowerCase().includes(q) || i.tag?.toLowerCase().includes(q));
  });

  readonly bytes = formatBytes;
  readonly fmt = formatDate;
  readonly sid = shortId;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.images().subscribe({
      next: (r) => {
        this.images.set(r.images ?? []);
        this.loading.set(false);
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudieron cargar las imágenes.');
        this.loading.set(false);
      },
    });
  }
}
