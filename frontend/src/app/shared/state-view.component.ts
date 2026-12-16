import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-state-view',
  standalone: true,
  template: `
    @if (loading) {
      <div class="sv">
        <div class="spinner"></div>
        <p class="muted">Cargando…</p>
      </div>
    } @else if (error) {
      <div class="sv sv-error">
        <div class="sv-icon">⚠️</div>
        <p class="sv-title">Algo salió mal</p>
        <p class="muted sv-msg">{{ error }}</p>
        <button class="btn btn-ghost" (click)="retry.emit()">Reintentar</button>
      </div>
    } @else if (empty) {
      <div class="sv">
        <div class="sv-icon">{{ emptyIcon }}</div>
        <p class="sv-title">{{ emptyText }}</p>
      </div>
    } @else {
      <ng-content></ng-content>
    }
  `,
  styles: [
    `
      .sv {
        display: grid;
        place-items: center;
        gap: 0.75rem;
        text-align: center;
        padding: 3.5rem 1rem;
      }
      .sv-title {
        font-weight: 600;
        font-size: 1rem;
        margin: 0;
      }
      .sv-msg {
        max-width: 32rem;
        margin: 0;
      }
      .sv-icon {
        font-size: 2.4rem;
        filter: drop-shadow(0 6px 18px var(--c-primary-glow));
      }
      .spinner {
        width: 42px;
        height: 42px;
        border-radius: 50%;
        border: 3px solid var(--c-primary-dim);
        border-top-color: var(--c-primary);
        animation: spin 0.8s linear infinite;
      }
    `,
  ],
})
export class StateViewComponent {
  @Input() loading = false;
  @Input() error: string | null = null;
  @Input() empty = false;
  @Input() emptyText = 'Sin datos para mostrar';
  @Input() emptyIcon = '🐳';
  @Output() retry = new EventEmitter<void>();
}
