# Privacy Manifesto

## Our Commitment

ScreenClock is built on a simple principle: **your data belongs to you, and only you**.

We believe you should be able to track your screen time without sacrificing your privacy. That's why ScreenClock is designed from the ground up to be the most privacy-respecting screen time tracker available.

## What We Collect

### Screen On/Off Events Only
ScreenClock detects only two things:
1. When your screen turns on
2. When your screen turns off

That's it. We calculate the duration between these events to give you your total screen time.

### What We DON'T Collect
- Which apps you use
- How long you spend in each app
- Your browsing history
- Your location
- Your contacts
- Your messages
- Your photos
- Your files
- Anything else on your device

## Technical Guarantees

### No Internet Permission
```xml
<!-- We do NOT request this permission -->
<uses-permission android:name="android.permission.INTERNET" />
```

ScreenClock has **no INTERNET permission**. This means your data physically cannot leave your device. No server can receive your data because the app cannot make network connections.

### No Invasive APIs
```xml
<!-- We do NOT use these -->
<uses-permission android:name="android.permission.PACKAGE_USAGE_STATS" />
<uses-permission android:name="android.permission.BIND_ACCESSIBILITY_SERVICE" />
```

We don't use Usage Stats API or Accessibility Services. These APIs would allow us to see which apps you use and what you do in them. We intentionally avoid them.

### No Analytics SDKs
ScreenClock contains:
- ❌ No Firebase Analytics
- ❌ No Google Analytics
- ❌ No Crashlytics
- ❌ No Mixpanel
- ❌ No Amplitude
- ❌ No third-party SDKs of any kind

## Where Your Data Lives

All your data is stored locally on your device in a private SQLite database. The database is located in the app's private storage directory, which only ScreenClock can access.

```
/data/data/com.screenclock/databases/screenclock_database
```

Other apps cannot read this data. Even with a rooted device, accessing this data requires deliberate action on your part.

## Data Retention

By default:
- **Session data**: Retained for 90 days, then automatically deleted
- **Daily summaries**: Retained indefinitely

You can:
- Change the retention period in Settings
- Export all your data as CSV at any time
- Delete all data from Settings

## Data Export

You can export all your screen time data as a CSV file at any time. This file is saved to your device's Downloads folder and contains:
- Date
- Total screen time
- Number of sessions
- Longest session
- Average session duration

## Your Rights

You have complete control over your data:

1. **Right to Access**: View all your data in the app dashboard
2. **Right to Export**: Export all data as CSV anytime
3. **Right to Delete**: Clear all data from Settings
4. **Right to Modify**: Adjust retention periods as you wish

## Open Questions We've Considered

### Why not open source?
We're considering open-sourcing ScreenClock to provide full transparency. This would allow anyone to verify our privacy claims by inspecting the code.

### Why use SYSTEM_ALERT_WINDOW?
The floating timer requires this permission to display over other apps. We use it only to show the timer overlay - nothing else. The permission is optional; you can disable the overlay in Settings and still use the dashboard.

### Could you add per-app tracking later?
We will never add per-app tracking. It would require requesting PACKAGE_USAGE_STATS permission, which you would see and could reject. Our commitment to privacy is fundamental to what ScreenClock is.

## Contact

If you have questions about our privacy practices, please open an issue on our GitHub repository.

---

*Last updated: February 2026*
