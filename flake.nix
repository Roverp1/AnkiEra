{
  description = "ReadEra to anki cards pipeline + Android word capture app";

  inputs = {
    nixpkgs.url = "github:nixos/nixpkgs/release-25.11";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs = {
    nixpkgs,
    flake-utils,
    ...
  } @ inputs:
    flake-utils.lib.eachDefaultSystem (
      system: let
        # Import nixpkgs with Android SDK license acceptance
        pkgs = import nixpkgs {
          inherit system;
          config = {
            android_sdk.accept_license = true;
            allowUnfree = true; # Android SDK components
          };
        };

        # Compose Android SDK with necessary components for Android 15 development
        # Include both 35.0.0 and 34.0.0 - AGP 8.2+ requires 34.0.0 minimum
        androidComposition = pkgs.androidenv.composeAndroidPackages {
          platformVersions = ["35"]; # Android 15
          buildToolsVersions = ["35.0.0" "34.0.0"];
          abiVersions = ["arm64-v8a"]; # For modern Android devices
          includeEmulator = false;
          includeNDK = false;
          includeSources = false;
          includeSystemImages = false;
        };
      in {
        devShells = {
          # Python environment for processing ReadEra citations and mobile captures
          default = pkgs.mkShell {
            buildInputs = let
              python3WithPkgs = pkgs.python3.withPackages (ps:
                with ps; [
                  google-genai
                  genanki
                ]);
            in [python3WithPkgs];

            shellHook = ''
              if [ -f .env ]; then
                set -a
                source .env
                set +a
              fi
            '';
          };

          # Android development environment (without Android Studio)
          android = pkgs.mkShell {
            buildInputs = with pkgs; [
              # Android SDK and tools
              androidComposition.androidsdk

              # Build tools
              jdk17
              gradle

              # Kotlin tooling
              kotlin
              kotlin-language-server
              ktfmt

              sqlite
            ];

            ANDROID_HOME = "${androidComposition.androidsdk}/libexec/android-sdk";

            # Override aapt2 to use Nix store version (required for Gradle builds)
            GRADLE_OPTS = "-Dorg.gradle.project.android.aapt2FromMavenOverride=${androidComposition.androidsdk}/libexec/android-sdk/build-tools/34.0.0/aapt2";

            shellHook =
              # bash
              ''
                # Add platform-tools (adb, fastboot) to PATH
                export PATH="$ANDROID_HOME/platform-tools:$PATH"

                echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                echo "Android Development Environment Ready"
                echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                echo "ANDROID_HOME: $ANDROID_HOME"
                echo "JDK: ${pkgs.jdk17.version}"
                echo "Gradle: $(gradle --version 2>/dev/null | grep '^Gradle' || echo 'gradle available')"
                echo "Kotlin: $(kotlin -version 2>&1 | head -1)"
                echo ""
                echo "Next steps:"
                echo "  1. Navigate to word-capture/ directory"
                echo "  2. Build with: ./gradlew assembleDebug"
                echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
              '';
          };
        };
      }
    );
}
