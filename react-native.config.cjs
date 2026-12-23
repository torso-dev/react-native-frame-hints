// Autolinking: Android only. iOS needs no native module.
module.exports = {
  dependency: {
    platforms: {
      android: {
        packageImportPath: "import dev.torso.reactnativeframehints.TorsoFrameHintsPackage;",
        packageInstance: "new TorsoFrameHintsPackage()",
      },
      ios: null,
    },
  },
};
