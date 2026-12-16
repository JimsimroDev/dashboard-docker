import { Directive, ElementRef, Input, OnDestroy, inject } from '@angular/core';

/**
 * Lightweight 3D tilt driven by pointer position.
 * Restores with a spring easing on mouse leave — no external libs.
 */
@Directive({
  selector: '[appTilt]',
  host: {
    '(mousemove)': 'onMove($event)',
    '(mouseleave)': 'onLeave()',
  },
})
export class TiltDirective implements OnDestroy {
  @Input() tiltMax = 7;

  private readonly host: HTMLElement = inject(ElementRef).nativeElement;
  private raf = 0;

  onMove(ev: MouseEvent): void {
    const rect = this.host.getBoundingClientRect();
    if (rect.width === 0) return;
    const px = (ev.clientX - rect.left) / rect.width;
    const py = (ev.clientY - rect.top) / rect.height;
    const rx = (0.5 - py) * this.tiltMax * 2;
    const ry = (px - 0.5) * this.tiltMax * 2;

    cancelAnimationFrame(this.raf);
    this.raf = requestAnimationFrame(() => {
      this.host.style.transition = 'transform 0.09s linear';
      this.host.style.transform = `perspective(900px) rotateX(${rx.toFixed(2)}deg) rotateY(${ry.toFixed(2)}deg)`;
      this.host.style.setProperty('--mx', `${(px * 100).toFixed(1)}%`);
      this.host.style.setProperty('--my', `${(py * 100).toFixed(1)}%`);
    });
  }

  onLeave(): void {
    cancelAnimationFrame(this.raf);
    this.host.style.transition = 'transform 0.7s cubic-bezier(0.34, 1.56, 0.64, 1)';
    this.host.style.transform = 'perspective(900px) rotateX(0deg) rotateY(0deg)';
  }

  ngOnDestroy(): void {
    cancelAnimationFrame(this.raf);
  }
}
