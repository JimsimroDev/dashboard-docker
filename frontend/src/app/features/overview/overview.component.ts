import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { ApiFailure } from '../../core/api.service';
import { PageHeaderComponent } from '../../shared/page-header.component';
import { StateViewComponent } from '../../shared/state-view.component';
import { TiltDirective } from '../../shared/tilt.directive';

interface Counts {
  containers: number;
  images: number;
  networks: number;
  volumes: number;
}

@Component({
  selector: 'app-overview',
  standalone: true,
  imports: [RouterLink, PageHeaderComponent, StateViewComponent, TiltDirective],
  template: `
    <app-page-header
      eyebrow="Panel"
      title="Todo tu Docker, de un vistazo"
      subtitle="Resumen en vivo de lo que corre en este host. Solo lectura."
    />

    <app-state-view [loading]="loading()" [error]="error()" (retry)="load()">
      <div class="health-banner card" [class.up]="healthOk()">
        <div class="health-left">
          <span class="pulse" [class.ok]="healthOk()" [class.bad]="!healthOk()"></span>
          <div>
            <strong>{{ healthOk() ? 'Backend saludable' : 'Backend sin respuesta' }}</strong>
            <p class="muted mono">{{ health() || '—' }}</p>
          </div>
        </div>
        <span class="chip">{{ healthOk() ? 'online' : 'offline' }}</span>
      </div>

      <div class="grid">
        @for (c of cards(); track c.key) {
          <a
            class="metric card"
            appTilt
            [routerLink]="c.link"
            [style.--accent]="c.accent"
          >
            <span class="metric-ico">{{ c.icon }}</span>
            <span class="metric-value">{{ c.value }}</span>
            <span class="metric-label">{{ c.label }}</span>
            <span class="metric-link muted">Ver {{ c.linkLabel }} →</span>
          </a>
        }
      </div>
    </app-state-view>
  `,
  styles: [
    `
      .health-banner {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 1rem;
        padding: 1.1rem 1.4rem;
        margin-bottom: 1.8rem;
        border-color: var(--c-border);
      }
      .health-banner.up {
        border-color: rgba(98, 224, 161, 0.3);
        box-shadow: 0 0 0 1px rgba(98, 224, 161, 0.08), var(--sh-1);
      }
      .health-left {
        display: flex;
        align-items: center;
        gap: 1rem;
      }
      .health-left p {
        margin: 0.1rem 0 0;
        font-size: 0.78rem;
      }
      .pulse {
        width: 14px;
        height: 14px;
        border-radius: 50%;
        flex: none;
      }
      .pulse.ok {
        background: var(--c-ok);
        animation: pulse-ring 2s infinite;
      }
      .pulse.bad {
        background: var(--c-err);
        box-shadow: 0 0 0 5px rgba(244, 124, 146, 0.16);
      }
      .grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
        gap: 1.1rem;
      }
      .metric {
        position: relative;
        display: flex;
        flex-direction: column;
        gap: 0.3rem;
        padding: 1.5rem;
        color: var(--c-text);
        overflow: hidden;
        transform-style: preserve-3d;
        transition: box-shadow 0.3s var(--ease);
        animation: fade-rise 0.5s var(--ease) both;
      }
      .metric::before {
        content: '';
        position: absolute;
        inset: 0;
        background: radial-gradient(
          340px circle at var(--mx, 50%) var(--my, 0%),
          color-mix(in srgb, var(--accent) 26%, transparent),
          transparent 60%
        );
        opacity: 0;
        transition: opacity 0.3s var(--ease);
      }
      .metric:hover::before {
        opacity: 1;
      }
      .metric:hover {
        box-shadow: var(--sh-glow);
      }
      .metric-ico {
        font-size: 1.7rem;
        position: relative;
        z-index: 1;
      }
      .metric-value {
        font-size: 2.6rem;
        font-weight: 800;
        line-height: 1;
        letter-spacing: -0.03em;
        position: relative;
        z-index: 1;
        color: var(--accent);
      }
      .metric-label {
        font-weight: 600;
        position: relative;
        z-index: 1;
      }
      .metric-link {
        font-size: 0.78rem;
        margin-top: 0.3rem;
        position: relative;
        z-index: 1;
        transition: transform 0.25s var(--spring);
      }
      .metric:hover .metric-link {
        transform: translateX(4px);
      }
    `,
  ],
})
export class OverviewComponent implements OnInit {
  private readonly api = inject(ApiService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly health = signal<string>('');
  readonly counts = signal<Counts>({ containers: 0, images: 0, networks: 0, volumes: 0 });

  readonly healthOk = () => this.health().toLowerCase().includes('up') || this.health().toLowerCase().includes('ok') || this.health().length > 0;

  cards = () => {
    const c = this.counts();
    return [
      { key: 'containers', label: 'Contenedores', value: c.containers, icon: '📦', link: '/containers', linkLabel: 'contenedores', accent: '#c267d4' },
      { key: 'images', label: 'Imágenes', value: c.images, icon: '🖼️', link: '/images', linkLabel: 'imágenes', accent: '#986fa1' },
      { key: 'networks', label: 'Redes', value: c.networks, icon: '🕸️', link: '/networks', linkLabel: 'redes', accent: '#c267d4' },
      { key: 'volumes', label: 'Volúmenes', value: c.volumes, icon: '🗄️', link: '/volumes', linkLabel: 'volúmenes', accent: '#986fa1' },
    ];
  };

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.health().subscribe({ next: (h) => this.health.set(h), error: () => this.health.set('') });

    forkJoin({
      containers: this.api.containers(),
      images: this.api.images(),
      networks: this.api.networks(),
      volumes: this.api.volumes(),
    }).subscribe({
      next: (r) => {
        this.counts.set({
          containers: r.containers.containers.length,
          images: r.images.images.length,
          networks: r.networks.networks.length,
          volumes: r.volumes.volumes.length,
        });
        this.loading.set(false);
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo cargar el resumen.');
        this.loading.set(false);
      },
    });
  }
}
