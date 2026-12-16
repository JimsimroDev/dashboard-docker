import { Component, OnInit, inject, signal } from '@angular/core';
import { ApiService, ApiFailure } from '../../core/api.service';
import { Network } from '../../core/models/api.models';
import { PageHeaderComponent } from '../../shared/page-header.component';
import { StateViewComponent } from '../../shared/state-view.component';
import { TiltDirective } from '../../shared/tilt.directive';
import { shortId } from '../../shared/format';

@Component({
  selector: 'app-networks-list',
  standalone: true,
  imports: [PageHeaderComponent, StateViewComponent, TiltDirective],
  template: `
    <app-page-header eyebrow="Docker" title="Redes" subtitle="Redes virtuales donde se conectan los contenedores." />

    <app-state-view
      [loading]="loading()"
      [error]="error()"
      [empty]="!loading() && !error() && networks().length === 0"
      emptyText="No hay redes"
      emptyIcon="🕸️"
      (retry)="load()"
    >
      <div class="grid">
        @for (n of networks(); track n.id) {
          <article class="net card" appTilt>
            <div class="net-head">
              <strong class="name">{{ n.name }}</strong>
              <span class="chip mono">{{ n.driver }}</span>
            </div>
            <div class="net-meta">
              <span class="chip mono">scope: {{ n.scope }}</span>
              <span class="chip mono">{{ sid(n.id) }}</span>
            </div>
            <div class="net-foot">
              <span class="dim small">{{ n.containers.length }} contenedor(es)</span>
              <div class="dots">
                @for (c of n.containers.slice(0, 5); track c) {
                  <span class="cnt mono" [title]="c">{{ sid(c, 6) }}</span>
                }
                @if (n.containers.length > 5) {
                  <span class="chip">+{{ n.containers.length - 5 }}</span>
                }
                @if (n.containers.length === 0) {
                  <span class="dim small">sin contenedores</span>
                }
              </div>
            </div>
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
      .net {
        display: flex;
        flex-direction: column;
        gap: 0.7rem;
        padding: 1.3rem;
        transform-style: preserve-3d;
        animation: fade-rise 0.45s var(--ease) both;
        transition: box-shadow 0.25s var(--ease);
      }
      .net:hover {
        box-shadow: var(--sh-glow);
      }
      .net-head {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 0.6rem;
      }
      .name {
        font-size: 1.1rem;
        word-break: break-word;
      }
      .net-meta {
        display: flex;
        gap: 0.4rem;
        flex-wrap: wrap;
      }
      .net-foot {
        display: flex;
        flex-direction: column;
        gap: 0.4rem;
        margin-top: auto;
        padding-top: 0.4rem;
        border-top: 1px solid var(--c-border);
      }
      .dots {
        display: flex;
        gap: 0.3rem;
        flex-wrap: wrap;
      }
      .cnt {
        font-size: 0.68rem;
        padding: 0.18rem 0.45rem;
        border-radius: var(--r-sm);
        background: rgba(194, 103, 212, 0.1);
        color: var(--c-text-muted);
      }
      .small {
        font-size: 0.76rem;
      }
    `,
  ],
})
export class NetworksListComponent implements OnInit {
  private readonly api = inject(ApiService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly networks = signal<Network[]>([]);
  readonly sid = shortId;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.networks().subscribe({
      next: (r) => {
        this.networks.set(r.networks ?? []);
        this.loading.set(false);
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudieron cargar las redes.');
        this.loading.set(false);
      },
    });
  }
}
