"use strict";

const assert = require("node:assert/strict");
const test = require("node:test");
const { createTrayImage } = require("../src/tray-icon");

test("tray keeps the full 32px artwork at 2x and resizes the full image for 1x", () => {
  const calls = [];
  const small = { addRepresentation(value) { calls.push(value); } };
  const nativeImage = {
    createFromPath(sourcePath) {
      calls.push(sourcePath);
      return {
        isEmpty: () => false,
        resize(options) { calls.push(options); return small; },
        toDataURL: () => "data:image/png;base64,full",
      };
    },
  };
  assert.equal(createTrayImage(nativeImage, "C:/icons/32x32.png"), small);
  assert.deepEqual(calls, [
    "C:/icons/32x32.png",
    { width: 16, height: 16, quality: "best" },
    { scaleFactor: 2, dataURL: "data:image/png;base64,full" },
  ]);
});

test("tray icon safely returns an empty image when its source cannot be loaded", () => {
  const empty = { empty: true };
  const nativeImage = {
    createFromPath() { return { isEmpty() { return true; } }; },
    createEmpty() { return empty; },
  };
  assert.equal(createTrayImage(nativeImage, "missing.png"), empty);
});

test("tray keeps its 1x icon if adding a second scale fails", () => {
  const image = { addRepresentation() { throw new Error("unsupported"); } };
  const source = { isEmpty: () => false, resize: () => image, toDataURL: () => "data:" };
  assert.equal(createTrayImage({ createFromPath: () => source }, "32x32.png"), image);
});
