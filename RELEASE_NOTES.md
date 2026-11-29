# Techy Player v1.2.0 Release Notes

**Version:** 1.2.0 (versionCode 5)  
**Package:** `com.techvisiondz.techyplayer`  
**Developer:** Tech Vision DZ  
**Platform:** Android (Min SDK 23, Target/Compile SDK 37)  

Techy Player v1.2.0 is a milestone release delivering a complete **Premium Modern** UI/UX transformation. The entire interface has been redesigned from the ground up with an elegant, contemporary aesthetic, refined typography, and cohesive visual hierarchy while preserving the robust, local-first Media3 ExoPlayer architecture.

---

## What’s New in v1.2.0

### Premium Violet Visual Identity
- Introduced a sophisticated **Premium Violet** color scheme (`#8B5CF6` / `#7C3AED`) with Electric Blue highlights (`#60A5FA`).
- Cohesive typography scale featuring tightened display titles, comfortable reading line heights, and refined pill-label letter tracking.
- Elevated surface architecture with subtle hairline top-edge highlights and tonal depth.

### Complete Theme Suite
- **7 Distinct Themes:** System Default, Dark, Light, AMOLED Black (pure OLED `#000000`), Ocean (cool cyan-teal), Sunset (warm amber/rose), and Dynamic Color (Android 12+ wallpaper Monet palette).
- **Theme Screen:** Visual 4-color palette swatch preview cards with active selection indicators.
- Full theme persistence across app restarts.

### Flagship Now Playing Experience
- **Hero Artwork Display:** Large 360 dp container with an ambient gradient glow reflecting the artwork.
- **Crossfade Transitions:** Smooth animated transitions when skipping between songs.
- **Redesigned Playback Controls:** 80 dp hero Play/Pause button with scale feedback, 58 dp Next/Previous buttons, and color-animated Shuffle and Repeat mode toggles.
- **Interactive Seek Bar:** Violet-accented slider with real-time scrub state and duration tracking.
- **Quick Action Bar:** Clean pill-style shortcuts for Queue, Equalizer, Lyrics, and Sleep Timer.

### Floating Mini Player
- **Next Track Control:** Added a dedicated Next button directly to the mini-player for rapid browsing.
- **Smooth Progress Bar:** Integrated animated linear progress indicator along the bottom edge.
- **Elevated Card Surface:** Floats gracefully above the navigation bar with clear typography.

### Redesigned Home Dashboard
- **Dynamic Greeting Header:** Contextual time-of-day greetings (Good morning/afternoon/evening) with a gradient brand badge.
- **Quick Access Shortcuts:** Modern dual-card shortcuts displaying live track and video library counts.
- **Recently Played Carousel:** Horizontal scrollable card carousel with album artwork.
- **Recently Added & Favorites:** High-polish rows and carousels with instant play and favorite toggling.

### Refined Music Library
- **Navigation Tabs:** All Songs, Artists, Albums, and Folders.
- **Search:** Rounded pill search bar with instant filtering across title, artist, and album.
- **Sorting Options:** Dropdown menu for sorting by Title, Artist, Album, Duration, and Recently Added.
- **Folder Navigation:** Full breadcrumb directory navigation with a single-tap "Play All" action.

### Synchronized Lyrics
- **Embedded & Online Support:** Reads embedded ID3/FLAC/MP4 tags and searches free LRCLIB lyrics when needed.
- **Real-Time Sync:** Auto-scrolling list highlighting the active lyric line with enlarged font and violet accent.
- **Interactive Seeking:** Tap any timestamped lyric line to seek audio playback directly to that moment.
- **Search Modal:** Dedicated bottom-sheet search dialog with synced badges.

### Clean & Organized Settings
- **Reorganized Categories:** Appearance & Themes, Playback Behavior, Audio Tools, Language Selection, Notifications, Privacy Policy, and About.
- **Streamlined:** Completely removed the legacy App Updates section per design specifications.

### Updated Android Widgets
- Re-skinned both compact (2x1 / 3x2) and expanded (4x2+) home-screen widgets with the dark violet surface (`#F212121E`) and subtle outline.
- Instant synchronization with background playback changes.

---

## Release Validation

- **Unit Tests:** 50 of 50 tests passed (100% pass rate).
- **Static Analysis:** Android Lint verified with 0 errors.
- **Target SDK:** Android 17 (compileSdk / targetSdk 37).
- **Signing Integrity:** Secure gating requiring environment/local.properties keystore parameters.
