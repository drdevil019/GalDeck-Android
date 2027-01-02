import { DeviceCapabilityPolicy } from '../common/DeviceCapabilityPolicy';
import { DesktopWindowMode, ScreenOrientationSetting } from '../model/AppModels';
import { OutputScaleGeometry, resolveOutputScale } from '../model/DisplayScalePolicy';
import { GalDeckView, gameAspect, phoneCanvas, phoneView, surfacePixel } from '../model/GalDeckViewport';
import { AppSettingsStore } from './AppSettingsStore';

// Shared by the desktop Ability and the optional transparent input subwindow.
// No per-frame polling. Wine supplies the actual toplevel size on commit.
export class GalDeckScreen {
  private static target: number = 0;
  private static aspects: Map<number, number> = new Map<number, number>();
  private static view: GalDeckView = phoneView(0, 0, 0);

  static supported(): boolean {
    const settings = AppSettingsStore.getInstance().getGlobalSettings();
    return DeviceCapabilityPolicy.isPhoneDevice() && !DeviceCapabilityPolicy.usesExpandedFoldDisplay() &&
      settings.desktopWindowMode === DesktopWindowMode.FULLSCREEN &&
      settings.desktopOrientation !== ScreenOrientationSetting.PORTRAIT && settings.wineDisplayRoute !== 'x11';
  }

  static output(percent: number, w: number, h: number, density: number): OutputScaleGeometry {
    if (w < h || !GalDeckScreen.supported() || !AppStorage.get<boolean>('vpp.game.session')) {
      return resolveOutputScale(percent, w, h, density);
    }
    const canvas = phoneCanvas(percent);
    const scale = Math.min(w / canvas.width, h / canvas.height);
    return { width: canvas.width, height: canvas.height, scale, boost: scale / Math.max(0.1, density) };
  }

  static select(id: number): void {
    GalDeckScreen.target = id;
    const aspect = id > 0 ? (GalDeckScreen.aspects.get(id) ?? 16 / 9) : 0;
    AppStorage.setOrCreate<number>('galdeck.aspect', aspect);
  }

  static reset(): void {
    GalDeckScreen.select(0);
    GalDeckScreen.aspects.clear();
    GalDeckScreen.view = phoneView(0, 0, 0);
  }

  static onWindow(id: number, event: string, data: string): void {
    if (event === 'destroyed') {
      GalDeckScreen.aspects.delete(id);
      if (id === GalDeckScreen.target) GalDeckScreen.select(0);
    } else if (event === 'resize') {
      try {
        const size = JSON.parse(data) as Record<string, number>;
        const aspect = gameAspect(size.w, size.h);
        if (aspect === GalDeckScreen.aspects.get(id)) return;
        GalDeckScreen.aspects.set(id, aspect);
        if (id === GalDeckScreen.target) GalDeckScreen.select(id);
      } catch (_) {
        // Keep the last valid geometry while a surface is being replaced.
      }
    }
  }

  static layout(width: number, height: number, aspect: number): GalDeckView {
    GalDeckScreen.view = phoneView(width, height, GalDeckScreen.supported() ? aspect : 0);
    return GalDeckScreen.view;
  }

  static x(px: number): number {
    const view = GalDeckScreen.view;
    return surfacePixel(px, view.width, view.scaleX);
  }

  static y(px: number): number {
    const view = GalDeckScreen.view;
    return surfacePixel(px, view.height, view.scaleY);
  }
}
