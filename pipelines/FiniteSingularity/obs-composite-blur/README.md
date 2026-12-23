# `FiniteSingularity/obs-composite-blur`

This pipeline publishes the Linux package of
[Composite Blur](https://github.com/FiniteSingularity/obs-composite-blur), an
OBS Studio plugin. Every hour it takes the packages from the project's GitHub
releases that Nexus at https://repo.regulad.xyz/ lacks, and uploads them to the
repository below. The project runs no `apt` repository of its own; from this
one, `apt` installs it, and gets upstream's updates the same way as any other
package's.

The repository, its signing key and the upload account are
[regulad/homelab](https://github.com/regulad/homelab)'s. This directory only
fills it.

## What it holds

`obs-composite-blur-<version>-x86_64-linux-gnu.deb`, from each release that has
one. Pre-releases are left out, as is the `-legacy` package for older OBS.
Upstream builds it for x86-64 alone.

## APT

`obs-composite-blur-apt` serves the suite `stable`, for every release, with one
component, `main`. Nexus signs its `InRelease`.

```sh
sudo install -d -m 0755 /etc/apt/keyrings
sudo curl -fsSL -o /etc/apt/keyrings/obs-composite-blur-apt.asc \
  https://repo.regulad.xyz/repository/keys/obs-composite-blur-apt.asc
sudo tee /etc/apt/sources.list.d/obs-composite-blur.sources >/dev/null <<'EOF'
Types: deb
URIs: https://repo.regulad.xyz/repository/obs-composite-blur-apt
Suites: stable
Components: main
Signed-By: /etc/apt/keyrings/obs-composite-blur-apt.asc
EOF
sudo apt update
sudo apt install obs-composite-blur
```

## How the pipeline fills it

- It reads the newest 100 releases of `FiniteSingularity/obs-composite-blur`
  through GitHub's API.
- It uploads what Nexus lacks, compared by SHA-256, after checking each download
  against the digest GitHub reports for it.
- The build is unstable while the newest release lacks the package, as after
  upstream renames it.
- `DRY_RUN` lists what a run would upload, without uploading.
