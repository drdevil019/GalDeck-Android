// Run on Node 22.13+ with the same ArkTS sources compiled into the HAP.
import { readFileSync } from 'node:fs';
import { stripTypeScriptTypes } from 'node:module';
import vm from 'node:vm';
import test from 'node:test';
import assert from 'node:assert/strict';

const load = file => readFileSync(new URL('../ets/' + file + '.ets', import.meta.url), 'utf8');
const code = [load('model/GalDeckViewport'), load('service/GalDeckScreen')]
  .join('\n').replace(/^import .+$/gm, '').replace(/^export /gm, '');

function fixture() {
  const storage = new Map([['vpp.game.session', true]]);
  const settings = { desktopWindowMode: 'fullscreen', desktopOrientation: 'landscape', wineDisplayRoute: 'wayland' };
  const timers = new Map();
  let serial = 0;
  const context = {
    AppStorage: { get: key => storage.get(key), setOrCreate: (k,v) => storage.set(k,v) },
    AppSettingsStore: { getInstance: () => ({ getGlobalSettings: () => settings }) },
    DeviceCapabilityPolicy: { isPhoneDevice: () => true, usesExpandedFoldDisplay: () => false },
    DesktopWindowMode: { FULLSCREEN: 'fullscreen' }, ScreenOrientationSetting: { PORTRAIT: 'portrait' },
    resolveOutputScale: (p,w,h) => ({ width: w, height: h }),
    setTimeout: (cb, ms) => { assert.equal(ms, 40); timers.set(++serial, cb); return serial; },
    clearTimeout: id => timers.delete(id)
  };
  const api = vm.runInNewContext(stripTypeScriptTypes(code) +
    '\n;({ TapRelease, phoneCanvas, phoneView, gameAspect, surfacePixel, GalDeckScreen })', context);
  return { ...api, storage, settings, timers, device: context.DeviceCapabilityPolicy };
}

test('Default canvas follows the GalDeck benchmark presets and respects UI scale', () => {
  const { GalDeckScreen: screen, phoneCanvas } = fixture();
  const preset = JSON.parse(readFileSync(new URL('../galdeck-ohos-preset.json', import.meta.url)));
  const output = screen.output(100, 2832, 1280, 3);
  for (const title of preset.galgameBenchmarkUnits) {
    assert.equal(output.width + 'x' + output.height, title.screenSize);
  }
  for (const percent of [NaN, 0, 75, 90, 100, 125, 150, 1000]) {
    const c = phoneCanvas(percent);
    assert.equal(c.width * 9, c.height * 16);
    assert.ok(c.width >= 848 && c.width <= 1712);
  }
});

test('Full frame reaches all four edges and touch reverses both centered fits', () => {
  const { GalDeckScreen: screen } = fixture();
  for (const [w,h] of [[2832,1280], [2400,1080], [1920,1080], [1280,720], [2224,1840]]) {
    for (const [cw,ch] of [[1280,720], [800,600], [1280,800], [2100,900]]) {
      const scale = Math.min(w/1280, h/720) * Math.min(1280/cw, 720/ch);
      const view = screen.layout(w, h, cw/ch);
      assert.ok(Math.abs(cw * scale * view.scaleX - w) < 1e-6);
      assert.ok(Math.abs(ch * scale * view.scaleY - h) < 1e-6);
      for (const t of [0, 0.01, 0.25, 0.5, 0.7, 0.99, 1]) {
        const x = screen.x(w*t), y = screen.y(h*t);
        assert.ok(Math.abs(x - (w/2 + (t-0.5)*cw*scale)) <= 1.00001);
        assert.ok(Math.abs(y - (h/2 + (t-0.5)*ch*scale)) <= 1.00001);
      }
    }
  }
});

test('Late game window, replacements and Steam/desktop reset do not leak transforms', () => {
  const { GalDeckScreen: screen, storage } = fixture();
  screen.select(7);
  assert.equal(storage.get('galdeck.aspect'), 16/9);
  screen.onWindow(7, 'resize', '{"w":800,"h":600}');
  screen.onWindow(7, 'resize', 'invalid');
  screen.onWindow(8, 'resize', '{"w":1920,"h":1080}');
  assert.equal(storage.get('galdeck.aspect'), 4/3);
  screen.select(8);
  screen.onWindow(7, 'destroyed', '');
  assert.equal(storage.get('galdeck.aspect'), 16/9);
  screen.onWindow(8, 'destroyed', '');
  assert.equal(storage.get('galdeck.aspect'), 0);
  screen.select(7);
  assert.equal(storage.get('galdeck.aspect'), 16/9);
  screen.reset();
  assert.equal(screen.x(0), 0);
  assert.equal(storage.get('galdeck.aspect'), 0);
});

test('Portrait, tablet, manual opt-out and invalid layouts keep native coordinates', () => {
  const { GalDeckScreen: screen, storage, settings, device, gameAspect } = fixture();
  for (const [w,h,aspect] of [[0,0,4/3], [0,100,4/3], [1080,2400,4/3], [2400,1080,0]]) {
    assert.equal(screen.layout(w,h,aspect).scaleX, 1);
    assert.equal(screen.x(17), 17);
  }
  assert.equal(gameAspect(0, 0), 16/9);
  assert.equal(gameAspect(1280, 752), 16/9);
  storage.set('vpp.game.session', false);
  assert.equal(screen.output(100,2400,1080,3).width, 2400);
  storage.set('vpp.game.session', true);
  settings.desktopWindowMode = 'floating';
  assert.equal(screen.layout(2400,1080,16/9).scaleX, 1);
  settings.desktopWindowMode = 'fullscreen';
  device.isPhoneDevice = () => false;
  assert.equal(screen.layout(2400,1080,16/9).scaleX, 1);
});

test('Quick taps, release timer and cancellation form exactly one pair per press', () => {
  const { TapRelease, timers } = fixture();
  const tap = new TapRelease(), events = [];
  const click = n => tap.click(() => events.push('down'+n), () => events.push('up'+n));
  click(1);
  assert.deepEqual(events, ['down1']);
  click(2);
  assert.deepEqual(events, ['down1','up1','down2']);
  assert.equal(timers.size, 1);
  [...timers.values()][0]();
  tap.flush();
  click(3);
  tap.flush();
  tap.flush();
  assert.equal(timers.size, 0);
  assert.deepEqual(events, ['down1','up1','down2','up2','down3','up3']);
});
