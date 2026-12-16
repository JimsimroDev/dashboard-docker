import { Component, OnInit, inject, signal } from '@angular/core';
import { ApiService, ApiFailure } from '../../core/api.service';
import { Volume } from '../../core/models/api.models';
import { PageHeaderComponent } from '../../shared/page-header.component';
import { StateViewComponent } from '../../shared/state-view.component';
import { TiltDirective } from '../../shared/tilt.directive';

@Component({
  selector: 'app-volumes-list',
  standalone: true,
  imports: [PageHeaderComponent, StateViewComponent, TiltDirective],
  template: `
    <app-page-header eyebrow="Docker" title="Volúmenes" subtitle="Almacenamiento persistente de los contenedores." />

    <app-state-view
      [loading]="loading()"
      [error]="error()"
      [empty]="!loading() && !error() && volumes().length === 0"
      emptyText="No hay volúmenes"
      emptyIcon="🗄️"
      (retry)="load()"
    >
      <div class="grid">
        @for (v of volumes(); track v.name) {
          <article class="vol card" appTilt>
            <div class="vol-head">
              <strong class="name">{{ v.name }}</strong>
              <span class="count" [class.used]="v.containers > 0">{{ v.containers }}</span>
            </div>
            <div class="vol-meta">
              <span class="chip mono">{{ v.driver }}</span>
              <span class="chip mono">scope: {{ v.scope }}</span>
            </div>
            <span class="dim small">
              {{ v.containers > 0 ? v.containers + ' contenedor(es) usando este volumen' : 'sin uso' }}
            </span>
          </article>
        }
      </div>
    </app-state-view>
  `,
  styles: [
    `
      .grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 1rem;
      }
      .vol {
        display: flex;
        flex-direction: column;
        gap: 0.7rem;
        padding: 1.3rem;
        transform-style: preserve-3d;
        animation: fade-rise 0.45s var(--ease) both;
        transition: box-shadow 0.25s var(--ease);
      }
      .vol:hover {
        box-shadow: var(--sh-glow);
      }
      .vol-head {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 0.6rem;
      }
      .name {
        font-size: 1.1rem;
        word-break: break-word;
      }
      .count {
        display: grid;
        place-items: center;
        min-width: 38px;
        height: 38px;
        border-radius: 12px;
        font-weight: 800;
        font-size: 1.05rem;
        color: var(--c-text-dim);
        background: rgba(255, 255, 255, 0.05);
        transition: all 0.25s var(--spring);
      }
      .count.used {
        color: #fff;
        background: linear-gradient(140deg, var(--c-primary), var(--c-primary-soft));
        box-shadow: 0 8px 20px rgba(194, 103, 212, 0.35);
      }
      .vol-meta {
        display: flex;
        gap: 0.4rem;
        flex-wrap: wrap;
      }
      .small {
        font-size: 0.78rem;
        margin-top: auto;
      }
    `,
  ],
})
export class VolumesListComponent implements OnInit {
  private readonly api = inject(ApiService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly volumes = signal<Volume[]>([]);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.volumes().subscribe({
      next: (r) => {
        this.volumes.set(r.volumes ?? []);
        this.loading.set(false);
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudieron cargar los volúmenes.');
        this.loading.set(false);
      },
    });
  }
}
