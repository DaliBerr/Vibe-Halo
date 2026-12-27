"use strict";

// The plush angel fills the 32px artwork, including the wings and halo.
function createTrayImage(nativeImage, sourcePath) {
  let image;
  try {
    const source = nativeImage.createFromPath(sourcePath);
    if (source.isEmpty()) return nativeImage.createEmpty();
    image = source.resize({ width: 16, height: 16, quality: "best" });
    image.addRepresentation({ scaleFactor: 2, dataURL: source.toDataURL() });
  } catch {
    // Keep the 1x image if the platform cannot add a second representation.
  }
  return image || nativeImage.createEmpty();
}

module.exports = { createTrayImage };
