# Create all files/folders at once (Windows CMD)

Yes — use this one-shot script:

- `docs/create_ravenguard_scaffold.bat`

## How to use

1. Copy `create_ravenguard_scaffold.bat` to your Windows machine.
2. Open **Command Prompt**.
3. Run one of these:

```cmd
create_ravenguard_scaffold.bat
```

or with target folder:

```cmd
create_ravenguard_scaffold.bat D:\Projects
```

This creates:

- `D:\Projects\RavenGuard\...` (or current directory if no argument)
- All folders and empty files from the required structure.

## Tip for GitHub-hosted project

If structure already exists on GitHub and you want everything locally at once:

```cmd
git clone <your-repo-url>
```

That is the fastest and safest method because it preserves the exact tree and file contents.
