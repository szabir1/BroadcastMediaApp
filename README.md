# BroadcastMediaApp

BroadcastMediaApp is an Android application developed to practice fragments, activities, the Navigation Drawer, broadcast receivers, gesture handling, image loading, and media playback.

## Features

### 1. Navigation Drawer

The application contains a Navigation Drawer with the following menu options:

- Broadcast Receiver
- Image Scale
- Video
- Audio

Each menu option opens its corresponding Fragment.

### 2. Broadcast Receiver

The Broadcast Receiver screen contains a Spinner with two options:

- Custom Broadcast Receiver
- System Battery Notification Receiver

#### Custom Broadcast Receiver

- The user enters a plain-text message in the second Activity.
- The message is passed to the third Activity using an Intent.
- A custom BroadcastReceiver receives the message.
- The received message is displayed on the screen.

#### System Battery Notification Receiver

- The application listens for `Intent.ACTION_BATTERY_CHANGED`.
- It receives the current battery level from the Android system.
- The battery percentage is displayed with a progress bar.

### 3. Image Scale

- Loads an image from an internet URL.
- Displays a loading indicator while downloading.
- Supports pinch-to-zoom gestures.
- Allows zooming between 1x and 4x.
- Includes Reset Zoom and Reload Image buttons.

### 4. Video Player

- Plays a local MP4 video from the `res/raw` folder.
- Uses Android `VideoView`.
- Supports Play, Pause, and Stop operations.
- Uses an H.264 encoded MP4 file for compatibility.

### 5. Audio Player

- Plays a local MP3 audio file from the `res/raw` folder.
- Uses Android `MediaPlayer`.
- Supports Play, Pause, Stop, and Seek operations.
- Displays the current playback time and total duration.

## Technologies Used

- Kotlin
- XML layouts
- Android Fragments
- Android Activities
- Navigation Component
- Navigation Drawer
- ViewBinding
- BroadcastReceiver
- ScaleGestureDetector
- HttpURLConnection
- VideoView
- MediaPlayer
- ConstraintLayout
- Material Components

## Project Requirements

- Minimum SDK: API 21
- Target SDK: API 36
- Language: Kotlin
- User interface: XML Views