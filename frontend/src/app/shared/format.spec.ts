import { formatBytes, formatDate, shortId, statusKind } from './format';

describe('format helpers', () => {
  it('formats bytes into human units', () => {
    expect(formatBytes(0)).toBe('0 B');
    expect(formatBytes(512)).toBe('512 B');
    expect(formatBytes(1024)).toBe('1.0 KB');
    expect(formatBytes(1024 * 1024 * 1.5)).toBe('1.5 MB');
    expect(formatBytes(null)).toBe('—');
  });

  it('shortens ids and strips sha256 prefix', () => {
    expect(shortId('sha256:abcdef0123456789', 6)).toBe('abcdef');
    expect(shortId(null)).toBe('—');
  });

  it('classifies docker status strings', () => {
    expect(statusKind('Up 3 hours')).toBe('ok');
    expect(statusKind('running')).toBe('ok');
    expect(statusKind('paused')).toBe('warn');
    expect(statusKind('Exited (0) 2 days ago')).toBe('err');
    expect(statusKind('')).toBe('idle');
  });

  it('returns an em dash for invalid dates', () => {
    expect(formatDate('not-a-date')).toBe('—');
    expect(formatDate(undefined)).toBe('—');
  });
});
