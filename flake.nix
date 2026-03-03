{
  description = "ReadEra to anki cards pipeline + Android word capture app";

  inputs = {
    nixpkgs.url = "github:nixos/nixpkgs/release-25.11";
    flake-utils.url = "github:numtide/flake-utils";

    # kotlin-lsp from pending PR #435169 (official JetBrains LSP implementation)
    # Will switch to nixpkgs once PR merges
    nixpkgs-kotlin-lsp = {
      url = "github:p-louis/nixpkgs/add-kotlin-lsp-package";
      flake = false;
    };
  };

  outputs = {
    nixpkgs,
    flake-utils,
    nixpkgs-kotlin-lsp,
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
          overlays = [
            # Add kotlin-lsp from PR #435169
            (final: prev: {
              kotlin-lsp = final.callPackage "${nixpkgs-kotlin-lsp}/pkgs/by-name/ko/kotlin-lsp/package.nix" {};
            })
          ];
        };

        # Compose Android SDK with necessary components for Android 15 development
        buildToolsVersion = "35.0.0";
        androidComposition = pkgs.androidenv.composeAndroidPackages {
          platformVersions = ["35"]; # Android 15
          buildToolsVersions = [buildToolsVersion];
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

              # Kotlin tooling - official LSP from JetBrains
              kotlin
              kotlin-lsp
              ktfmt

              # Also include Python tools for unified workflow
              (python3.withPackages (ps:
                with ps; [
                  google-genai
                  genanki
                ]))
            ];

            ANDROID_HOME = "${androidComposition.androidsdk}/libexec/android-sdk";

            # Override aapt2 to use Nix store version (required for Gradle builds)
            GRADLE_OPTS = "-Dorg.gradle.project.android.aapt2FromMavenOverride=$ANDROID_HOME/build-tools/${buildToolsVersion}/aapt2";

            shellHook = ''
              # Add platform-tools (adb, fastboot) to PATH
              export PATH="$ANDROID_HOME/platform-tools:$PATH"

              # Load .env if present
              if [ -f .env ]; then
                set -a
                source .env
                set +a
              fi

              echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
              echo "Android Development Environment Ready"
              echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
              echo "ANDROID_HOME: $ANDROID_HOME"
              echo "JDK: ${pkgs.jdk17.version}"
              echo "Gradle: $(gradle --version 2>/dev/null | grep '^Gradle' || echo 'gradle available')"
              echo "Kotlin: $(kotlin -version 2>&1 | head -1)"
              echo "Kotlin LSP: $(kotlin-lsp --version 2>&1 || echo 'kotlin-lsp available')"
              echo ""
              echo "Next steps:"
              echo "  1. Enable USB debugging on your Android 15 phone"
              echo "  2. Connect via USB and run: adb devices"
              echo "  3. Navigate to android-app/ directory"
              echo "  4. Build with: ./gradlew build"
              echo ""
              echo "Tip: Use 'adb logcat' to view phone logs"
              echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
            '';
          };
        };
      }
    );
}
