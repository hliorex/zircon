# Contributing to Zircon

Bug reports and focused pull requests are welcome.

Before opening a pull request:

1. Keep Zircon small and trigger-focused.
2. Do not add network access, analytics, advertising, or background work.
3. Preserve the rule that only media and voice-call volume may be changed.
4. Run the unit tests:

   ```bash
   ./gradlew test
   ```

5. Explain the Android version and device manufacturer if the change affects
   audio, assistant triggering, Usage Access, or the system volume panel.

By contributing, you agree that your contribution is licensed under the
GNU General Public License version 3.
