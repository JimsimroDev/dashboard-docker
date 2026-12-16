/** Formatting helpers shared across views. */

export function formatBytes(bytes: number | null | undefined): string {
  if (bytes == null || Number.isNaN(bytes)) return '—';
  if (bytes < 1024) return `${bytes} B`;
  const units = ['KB', 'MB', 'GB', 'TB'];
  let value = bytes / 1024;
  let i = 0;
  while (value >= 1024 && i < units.length - 1) {
    value /= 1024;
    i++;
  }
  return `${value.toFixed(value >= 100 ? 0 : 1)} ${units[i]}`;
}

export function formatDate(iso: string | null | undefined): string {
  if (!iso) return '—';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return '—';
  return d.toLocaleString('es-AR', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

/** Maps a docker status string to a visual state token. */
export function statusKind(status: string | null | undefined): 'ok' | 'warn' | 'err' | 'idle' {
  const s = (status ?? '').toLowerCase();
  if (s.includes('up') || s.includes('running')) return 'ok';
  if (s.includes('paused') || s.includes('restarting')) return 'warn';
  if (s.includes('exited') || s.includes('dead') || s.includes('created')) return 'err';
  return 'idle';
}

/** Short id for display. */
export function shortId(id: string | null | undefined, len = 12): string {
  if (!id) return '—';
  return id.replace(/^sha256:/, '').slice(0, len);
}
