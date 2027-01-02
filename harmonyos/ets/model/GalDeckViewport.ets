// GalDeck phone presentation. The compositor fits the game into Wine's desktop,
// then fits that desktop into its surface. Expand only the resulting content rect.
export interface GalDeckSize {
  width: number;
  height: number;
}

export interface GalDeckView {
  scaleX: number;
  scaleY: number;
  width: number;
  height: number;
}

export function phoneCanvas(percent: number): GalDeckSize {
  // Use multiples of 16x9 to avoid off-by-one bars, including at 125% UI scale.
  const zoom = Number.isFinite(percent) ? Math.max(75, Math.min(150, percent)) : 100;
  const units = Math.round(8000 / zoom);
  return { width: 16 * units, height: 9 * units };
}

export function gameAspect(width: number, height: number): number {
  // Ignore placeholder/splash buffers. Prefer the full canvas when the size is unknown.
  if (width < 320 || height < 200 || !Number.isFinite(width) || !Number.isFinite(height)) return 16 / 9;
  const aspect = width / height;
  if (aspect < 1 || aspect > 2.5) return 16 / 9;
  // Decorated Wine windows report their outer frame but present the client.
  if (Math.abs(aspect - 16 / 9) < 0.085) return 16 / 9;
  if (Math.abs(aspect - 4 / 3) < 0.055) return 4 / 3;
  return aspect;
}

export function phoneView(width: number, height: number, aspect: number): GalDeckView {
  const result: GalDeckView = { scaleX: 1, scaleY: 1, width, height };
  if (!(width >= height && height > 0 && aspect > 0) ||
      !Number.isFinite(width) || !Number.isFinite(height) || !Number.isFinite(aspect)) return result;
  const desktopH = Math.min(height, width * 9 / 16);
  const gameH = Math.min(desktopH, desktopH * 16 / 9 / aspect);
  result.scaleX = width / (gameH * aspect);
  result.scaleY = height / gameH;
  return result;
}

// Map physical window pixels back to the unscaled XComponent, including the
// compositor's original black bars. Native hit testing applies its own inverse fit.
export function surfacePixel(px: number, size: number, scale: number): number {
  if (!(size > 0 && scale > 1)) return Math.round(px);
  const span = size / scale;
  const offset = (size - span) / 2;
  return Math.max(Math.ceil(offset), Math.min(Math.ceil(offset + span) - 1, Math.round(offset + px / scale)));
}

export class TapRelease {
  private timer: number = -1;
  private release: (() => void) | null = null;

  // Keep a press visible across a 30 Hz polling interval, without delaying
  // its leading edge. A second tap must release the first one before pressing.
  click(press: () => void, release: () => void): void {
    this.flush();
    press();
    this.release = release;
    this.timer = setTimeout((): void => this.flush(), 40) as number;
  }

  flush(): void {
    if (this.timer >= 0) clearTimeout(this.timer);
    this.timer = -1;
    const release = this.release;
    this.release = null;
    if (release) release();
  }
}
