# `bitwarden/clients`

<!-- LTeX: rules-=SPURIOUS_APOSTROPHE -->
This pipeline publishes [Bitwarden desktop](https://github.com/bitwarden/clients)'s
Linux packages. Every hour it takes the packages from Bitwarden's GitHub
releases that Nexus at https://repo.regulad.xyz/ lacks, and uploads them to the
repositories below. Bitwarden runs no `apt` or `dnf` repository of its own;
from these, `apt` and `dnf` install it, and get upstream's updates the same way
as any other package's.
<!-- LTeX: rules#=SPURIOUS_APOSTROPHE -->

The repositories, their signing keys and the upload account are
[regulad/homelab](https://github.com/regulad/homelab)'s. This directory only
fills them.

## What they hold

`bit-Bitwarden-<version>-amd64.deb` and `bit-Bitwarden-<version>-x86_64.rpm`,
from each desktop release since 2026.11.0, the first to name its assets so.
Pre-releases are left out.

<!-- LTeX: rules-=EN_A_VS_AN -->
- Upstream also publishes an `oss-` build. Its packages have the same name and
  version as the `bit-` build's, so one repository can't hold both.
<!-- LTeX: rules#=EN_A_VS_AN -->
- Upstream builds the packages for x86-64 alone.

## Debian and Ubuntu: APT

`bitwarden-clients-apt` serves the suite `stable`, for every release, with one
component, `main`. Nexus signs its `InRelease`.

```sh
sudo install -d -m 0755 /etc/apt/keyrings
sudo curl -fsSL -o /etc/apt/keyrings/bitwarden-clients-apt.asc \
  https://repo.regulad.xyz/repository/keys/bitwarden-clients-apt.asc
sudo tee /etc/apt/sources.list.d/bitwarden-clients.sources >/dev/null <<'EOF'
Types: deb
URIs: https://repo.regulad.xyz/repository/bitwarden-clients-apt
Suites: stable
Components: main
Signed-By: /etc/apt/keyrings/bitwarden-clients-apt.asc
EOF
sudo apt update
sudo apt install bitwarden
```

## Fedora and Enterprise Linux: YUM

`bitwarden-clients-rpm` serves the RPMs. Nexus signs its metadata, not the
RPMs, and upstream leaves those unsigned too. So `dnf` checks the signed
metadata (`repo_gpgcheck=1`) and each RPM's checksum against it, but no
signature on the RPMs themselves (`gpgcheck=0`). In
`/etc/yum.repos.d/bitwarden-clients.repo`:

```ini
[bitwarden-clients]
name=Bitwarden desktop
baseurl=https://repo.regulad.xyz/repository/bitwarden-clients-rpm/
enabled=1
repo_gpgcheck=1
gpgcheck=0
gpgkey=https://repo.regulad.xyz/repository/keys/bitwarden-clients-rpm.asc
```

Then `sudo dnf install bitwarden`.

## Keys

Check a key's fingerprint before you trust it:
`gpg --show-keys <repository>.asc` prints it.

| Repository | Fingerprint |
| --- | --- |
| `bitwarden-clients-apt` | `E5D2597EE0C13B002CB303752E32A06B18BD5F33` |
| `bitwarden-clients-rpm` | `B87A0BDCDCCC5064437C743004D9AA994BCA772B` |

## How the pipeline fills them

- It reads the newest 100 releases of `bitwarden/clients`, every product's,
  through GitHub's API, and takes the desktop's, tagged `desktop-v<version>`.
- It uploads what Nexus lacks, compared by SHA-256, after checking each download
  against the digest GitHub reports for it. RPMs go to
  `bitwarden-clients-rpm-hosted`, the hosted repository behind
  `bitwarden-clients-rpm`.
- The build is unstable while the newest desktop release lacks either package,
  as after upstream renames them.
- `DRY_RUN` lists what a run would upload, without uploading.
