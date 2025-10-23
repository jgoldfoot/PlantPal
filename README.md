# PlantPal - AI-Powered Plant Care Management

PlantPal is a native Android application that combines AI-powered plant identification and care research with Bluetooth soil moisture sensor integration to help you keep your plants healthy and thriving.

## Features

### Core Functionality

1. **Plant Management**
   - Add plants with custom names and photos
   - Manual species entry or AI-powered identification
   - Comprehensive plant library with care details
   - Notes and customization per plant

2. **AI Plant Research Integration**
   - Powered by Claude API (Anthropic)
   - Automatic research of care requirements when species is entered
   - Provides:
     - Optimal watering frequency
     - Soil moisture thresholds
     - Sunlight requirements
     - Temperature ranges
     - Seasonal watering adjustments
     - Specific care notes and tips
   - User-editable AI recommendations

3. **Bluetooth Soil Moisture Sensor Integration**
   - Compatible with Xiaomi Mi Flora (Flower Care) sensor
   - Real-time monitoring of:
     - Soil moisture (%)
     - Temperature (°C)
     - Light intensity (lux)
     - Soil conductivity/fertility (µS/cm)
   - Configurable polling intervals
   - Historical data tracking and visualization

4. **Smart Watering Alerts**
   - Automatic calendar event creation when watering is needed
   - Moisture threshold-based alerts
   - Seasonal adjustments for watering frequency
   - Integration with Android Calendar app

5. **Drought Mode**
   - Special mode for cacti and succulents
   - Configurable duration (days/weeks)
   - Suppresses watering alerts during drought period
   - Automatic expiration

## Technical Stack

- **Language**: Kotlin
- **Minimum SDK**: API 28 (Android 9.0)
- **Target SDK**: API 34 (Android 14)
- **Architecture**: MVVM with Repository pattern
- **Database**: Room for local persistence
- **UI**: Jetpack Compose with Material Design 3
- **Networking**: Retrofit + OkHttp
- **Background Work**: WorkManager
- **Bluetooth**: Android BLE APIs
- **Calendar**: CalendarContract Provider
- **AI**: Anthropic Claude API

## Project Structure

```
app/
├── src/main/java/com/plantpal/app/
│   ├── PlantPalApplication.kt          # Application class
│   ├── bluetooth/                       # BLE sensor integration
│   │   └── MiFloraService.kt
│   ├── calendar/                        # Calendar integration
│   │   └── CalendarService.kt
│   ├── data/
│   │   ├── api/                         # Claude API models & service
│   │   ├── local/                       # Room database
│   │   │   ├── dao/                     # Data Access Objects
│   │   │   ├── entity/                  # Database entities
│   │   │   └── PlantPalDatabase.kt
│   │   ├── model/                       # Data models
│   │   ├── preferences/                 # DataStore preferences
│   │   └── repository/                  # Repository pattern
│   ├── ui/
│   │   ├── navigation/                  # Navigation setup
│   │   ├── screen/                      # Compose screens
│   │   ├── theme/                       # Material theming
│   │   ├── viewmodel/                   # ViewModels
│   │   └── MainActivity.kt
│   └── worker/                          # WorkManager workers
│       └── SensorPollingWorker.kt
└── src/main/res/                        # Resources
```

## Setup Instructions

### 1. Prerequisites

- Android Studio Hedgehog or later
- Android device/emulator running Android 9.0 (API 28) or higher
- (Optional) Xiaomi Mi Flora sensor for physical testing
- Claude API key from Anthropic

### 2. Clone and Build

```bash
git clone <repository-url>
cd PlantPal
./gradlew build
```

### 3. Configure Claude API Key

#### Option A: Through the App (Recommended)
1. Launch the app
2. Navigate to Settings (gear icon)
3. Enter your Claude API key in the "Claude API Key" field
4. Tap "Save Settings"

#### Option B: Get API Key from Anthropic
1. Visit [https://console.anthropic.com/](https://console.anthropic.com/)
2. Sign up or log in
3. Navigate to API Keys section
4. Create a new API key
5. Copy the key (starts with `sk-ant-api...`)
6. Enter in PlantPal settings

**Important**: The API key is stored locally using Android DataStore and never leaves your device except for authenticated API calls to Anthropic's servers.

### 4. Permissions Setup

The app requires the following permissions:

- **Bluetooth**: For sensor communication
- **Location**: Required for BLE scanning on Android < 12
- **Camera**: For taking plant photos
- **Calendar**: For creating watering reminders
- **Notifications**: For watering alerts (Android 13+)
- **Internet**: For AI API calls

Permissions are requested at runtime when needed. The app includes a user-friendly onboarding flow.

## Using PlantPal

### Adding Your First Plant

1. Tap the **+** button on the home screen
2. Enter a name for your plant (required)
3. Optionally:
   - Take or select a photo
   - Enter the species name manually
   - Use AI identification (tap the sparkle icon after adding photo)
4. Add any notes
5. Tap "Save Plant"

If you enter a species name and have configured your Claude API key, PlantPal will automatically research care requirements.

### Pairing a Xiaomi Mi Flora Sensor

#### Prerequisites
- Xiaomi Mi Flora (Flower Care) sensor
- Fresh battery installed
- Bluetooth enabled on your device

#### Pairing Steps
1. Open a plant's detail page
2. Tap "Pair Sensor"
3. Remove the battery cover of your Mi Flora sensor to wake it
4. Grant Bluetooth permissions if prompted
5. Tap "Scan for Devices"
6. Select your sensor from the list (usually named "Flower care" or "Flower mate")
7. Tap "Pair Selected Device"
8. The sensor is now linked to this plant

#### Reading Sensor Data
- Tap the refresh icon on the plant detail page
- Data updates automatically based on polling interval (Settings)
- View real-time:
  - Soil moisture percentage
  - Temperature
  - Light intensity
  - Soil fertility (conductivity)

### Creating Watering Reminders

PlantPal can create calendar events to remind you to water:

1. Open a plant's detail page
2. Tap "Remind Me" under the Watering section
3. A calendar event is created based on:
   - Last watering date
   - Recommended watering frequency
   - Current season adjustments
   - Current soil moisture (if sensor paired)

The event appears in your default calendar app with a 1-hour advance reminder.

### Using Drought Mode

For cacti, succulents, and other drought-resistant plants:

1. Open the plant's detail page
2. Tap "Enable Drought Mode"
3. Select duration (default: 14 days)
4. Watering alerts are suppressed for this period
5. Tap "End Drought Mode" to resume normal monitoring

## Testing Without Physical Sensors

PlantPal includes a **Mock Sensor Mode** for testing:

1. Go to Settings
2. Enable "Mock Sensor Mode"
3. Tap "Save Settings"

When enabled:
- Sensor readings are simulated with realistic random values
- No physical Mi Flora sensor required
- Perfect for development and testing
- All other features work normally

Mock data includes:
- Moisture: 20-70%
- Temperature: 15-25°C
- Light: 500-10,500 lux
- Conductivity: 100-1,100 µS/cm

## Advanced Features

### Customizing Care Plans

AI-generated care plans can be edited:

1. Open plant detail page
2. Long-press on care requirements card
3. Edit values:
   - Watering frequency
   - Moisture thresholds
   - Light requirements
   - Temperature ranges
3. Changes are saved automatically
4. Flag is set to indicate user customization

### Historical Data

All sensor readings are stored locally:
- Up to 100 most recent readings per plant
- Automatic cleanup of data older than 90 days
- View trends in moisture, temperature, light over time
- Export capabilities (future feature)

### Seasonal Adjustments

Care plans include seasonal multipliers:
- **Summer**: Typically 1.2-1.5x more frequent watering
- **Winter**: Typically 0.6-0.8x less frequent watering
- Automatically applied when creating calendar events
- Based on AI research for specific species

## Troubleshooting

### Sensor Won't Connect
- Ensure Bluetooth is enabled
- Remove and reinsert battery to wake sensor
- Sensor must be within 3-5 meters
- Check Location permission is granted (required for BLE on older Android)
- Try rescanning

### API Calls Failing
- Verify API key is correct (check for copy-paste errors)
- Ensure internet connection is active
- Check API quota/billing at Anthropic console
- Review error message in app

### Calendar Events Not Appearing
- Grant Calendar permissions when prompted
- Check calendar app is installed and configured
- Verify notifications are enabled in Settings
- Check Android battery optimization settings

### App Crashes or Freezes
- Clear app cache: Settings > Apps > PlantPal > Clear Cache
- Reinstall the app
- Check Android version compatibility (min API 28)
- File a bug report with logs

## Privacy & Security

- All data stored locally on your device
- API key encrypted using Android DataStore
- No analytics or tracking
- No data sent to third parties except Claude API calls
- Calendar events are created locally
- Sensor data never leaves your device

## Future Enhancements

Planned features:
- [ ] Data visualization with graphs (moisture over time)
- [ ] Plant disease detection via AI vision
- [ ] Multi-plant sensor schedules
- [ ] Export/import plant database
- [ ] Widget for quick plant status
- [ ] Share plants with friends
- [ ] Community care tips
- [ ] Plant growth tracking photos

## Contributing

Contributions welcome! Please:
1. Fork the repository
2. Create a feature branch
3. Follow Kotlin coding conventions
4. Add tests for new features
5. Submit a pull request

## License

[Specify your license here]

## Support

For issues, questions, or feature requests:
- GitHub Issues: [Create an issue]
- Email: [your-email]
- Documentation: This README

## Acknowledgments

- **Anthropic** for Claude API
- **Xiaomi** for Mi Flora sensor protocol documentation
- **Android Community** for excellent libraries and tools
- **Open source contributors** to dependencies

## Technical Notes

### Mi Flora Sensor Protocol

The Xiaomi Mi Flora sensor uses BLE with these UUIDs:
- Service: `00001204-0000-1000-8000-00805f9b34fb`
- Data Characteristic: `00001a01-0000-1000-8000-00805f9b34fb`
- Realtime Characteristic: `00001a00-0000-1000-8000-00805f9b34fb`

Data format (9 bytes):
- Bytes 0-1: Temperature (little-endian, divide by 10)
- Bytes 2-6: Light (little-endian, lux)
- Byte 7: Moisture (percentage)
- Bytes 8-9: Conductivity (little-endian, µS/cm)

### API Usage

Claude API calls are made for:
1. Plant identification from photos (Vision API)
2. Care requirement research (Messages API)

Typical token usage:
- Identification: ~200 tokens
- Care research: ~1,500 tokens

Cost is minimal for personal use.

---

**Happy planting! 🌱**
