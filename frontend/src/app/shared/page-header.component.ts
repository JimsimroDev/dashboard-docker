import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-page-header',
  standalone: true,
  template: `
    <header class="ph">
      <div class="ph-main">
        @if (eyebrow) {
          <span class="ph-eyebrow">{{ eyebrow }}</span>
        }
        <h1 class="ph-title">{{ title }}</h1>
        @if (subtitle) {
          <p class="ph-sub muted">{{ subtitle }}</p>
        }
      </div>
      <div class="ph-actions"><ng-content></ng-content></div>
    </header>
  `,
  styles: [
    `
      .ph {
        display: flex;
        align-items: flex-end;
        justify-content: space-between;
        gap: 1rem;
        flex-wrap: wrap;
        margin-bottom: 1.6rem;
      }
      .ph-eyebrow {
        display: inline-block;
        font-size: 0.72rem;
        font-weight: 700;
        letter-spacing: 0.16em;
        text-transform: uppercase;
        color: var(--c-primary);
        margin-bottom: 0.4rem;
      }
      .ph-title {
        font-size: clamp(1.6rem, 1.2rem + 1.6vw, 2.4rem);
      }
      .ph-sub {
        margin: 0.35rem 0 0;
        max-width: 46ch;
      }
      .ph-actions {
        display: flex;
        gap: 0.6rem;
        align-items: center;
        flex-wrap: wrap;
      }
    `,
  ],
})
export class PageHeaderComponent {
  @Input() title = '';
  @Input() subtitle?: string;
  @Input() eyebrow?: string;
}
