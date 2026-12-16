import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService, ApiFailure } from '../../core/api.service';
import { Image } from '../../core/models/api.models';
import { PageHeaderComponent } from '../../shared/page-header.component';
import { StateViewComponent } from '../../shared/state-view.component';
import { formatBytes, formatDate } from '../../shared/format';

@Component({
  selector: 'app-image-detail',
  standalone: true,
  imports: [RouterLink, PageHeaderComponent, StateViewComponent],
  template: `
    <a class="back" routerLink="/images">← Imágenes</a>

    <app-state-view [loading]="loading()" [error]="error()" (retry)="load()">
      @if (image(); as img) {
        <app-page-header eyebrow="Imagen" [title]="img.name" [subtitle]="'tag: ' + (img.tag || 'latest')">
          <span class="chip mono">{{ bytes(img.size) }}</span>
        </app-page-header>

        <section class="info card">
          <div class="info-item">
            <span class="k dim">ID</span>
            <span class="v mono">{{ img.id }}</span>
          </div>
          <div class="info-item">
            <span class="k dim">Nombre</span>
            <span class="v mono">{{ img.name }}</span>
          </div>
          <div class="info-item">
            <span class="k dim">Tag</span>
            <span class="v mono">{{ img.tag || 'latest' }}</span>
          </div>
          <div class="info-item">
            <span class="k dim">Tamaño</span>
            <span class="v">{{ bytes(img.size) }}</span>
          </div>
          <div class="info-item">
            <span class="k dim">Creada</span>
            <span class="v">{{ fmt(img.createdAt) }}</span>
          </div>
        </section>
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
      .info {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
        gap: 1.2rem;
        padding: 1.4rem;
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
        word-break: break-all;
      }
    `,
  ],
})
export class ImageDetailComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly image = signal<Image | null>(null);

  readonly bytes = formatBytes;
  readonly fmt = formatDate;

  private id = '';

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') ?? '';
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.image(this.id).subscribe({
      next: (img) => {
        this.image.set(img);
        this.loading.set(false);
      },
      error: (e: unknown) => {
        this.error.set(e instanceof ApiFailure ? e.message : 'No se pudo cargar la imagen.');
        this.loading.set(false);
      },
    });
  }
}
