# Xiaomi Mi Flora Sensor Setup Guide

Complete guide for setting up and using the Xiaomi Mi Flora (Flower Care) Bluetooth sensor with PlantPal.

## What is the Mi Flora Sensor?

The Xiaomi Mi Flora (also called Flower Care or Flower Mate) is a Bluetooth Low Energy (BLE) sensor that measures:

- **Soil Moisture**: 0-100% (capacitive measurement)
- **Temperature**: -15°C to 50°C
- **Light Intensity**: 0-100,000 lux
- **Soil Fertility**: 0-2,000 µS/cm (conductivity)

It runs on a CR2032 coin cell battery (lasts 6-12 months) and communicates via BLE 4.1+.

## Purchasing a Mi Flora Sensor

### Where to Buy

- **Official**: Xiaomi stores, mi.com
- **Online**: Amazon, AliExpress, Banggood
- **Local**: Electronics stores, garden centers

**Price**: Typically $15-25 USD

### What to Look For

✅ **Authentic Mi Flora features:**
- "Flower Care" or "花花草草" branding
- Xiaomi logo
- White plastic body
- LED indicator light
- Removable battery cover

⚠️ **Avoid counterfeits:**
- Unusually low prices (<$10)
- No Xiaomi branding
- Poor build quality
- No LED indicator

## Initial Sensor Setup

### 1. Unboxing and Battery Installation

1. Remove sensor from packaging
2. Remove battery tab or protective sticker
3. If no battery included:
   - Open battery cover (twist counterclockwise)
   - Insert CR2032 battery (+ side up)
   - Close cover (twist clockwise)

### 2. Wake the Sensor

The sensor enters deep sleep mode to save battery. To wake:

1. Remove the battery cover
2. Wait 2-3 seconds
3. Replace the cover
4. LED should blink green once (indicates awake)

**Note**: Sensor stays awake for ~5 minutes, then sleeps again.

### 3. Test the Sensor

Before inserting in soil:

1. LED should blink when battery cover is opened
2. Sensor should appear in Bluetooth scans
3. Temperature reading should be reasonable (room temp)

## Pairing with PlantPal

### Prerequisites

- PlantPal app installed
- Bluetooth enabled on Android device
- Mi Flora sensor with fresh battery
- Android 9.0 or higher

### Pairing Steps

#### Step 1: Prepare Your Device

1. Open PlantPal
2. Go to Settings
3. Ensure Bluetooth is enabled on your phone
4. Grant all required permissions when prompted:
   - Bluetooth
   - Bluetooth Scan (Android 12+)
   - Bluetooth Connect (Android 12+)
   - Location (Android 11 and below)

#### Step 2: Add or Select a Plant

1. Add a new plant or open existing plant detail
2. Navigate to the plant's detail page
3. Scroll to "Sensor Data" section

#### Step 3: Initiate Pairing

1. Tap **"Pair Sensor"** button
2. Wake your Mi Flora sensor (remove battery cover)
3. Place sensor within 3-5 meters of your phone
4. Tap **"Scan for Devices"**

#### Step 4: Select Your Sensor

1. Wait for scan to complete (10-30 seconds)
2. Sensors appear in list with:
   - Name: "Flower care", "Flower mate", or similar
   - MAC address: e.g., `C4:7C:8D:XX:XX:XX`
   - Signal strength (RSSI)
3. Tap on your sensor to select
4. Tap **"Pair Selected Device"**

#### Step 5: Verify Pairing

1. You'll return to plant detail page
2. Sensor MAC address now linked to this plant
3. Tap **Refresh** icon to get first reading
4. Data should appear within 5-10 seconds

### Troubleshooting Pairing Issues

#### Sensor Not Found in Scan

**Solutions:**
- Wake sensor by removing battery cover
- Ensure sensor is within 3-5 meters
- Check sensor battery (LED should blink)
- Disable and re-enable Bluetooth
- Grant Location permission (required on older Android)
- Try moving away from other Bluetooth devices

#### Scan Finds Many Devices

**How to identify your Mi Flora:**
- Name contains "Flower", "care", or "mate"
- MAC address usually starts with `C4:7C:8D`
- Strongest signal (highest RSSI) is usually closest
- Remove battery from sensor - it should disappear from list

#### Connection Fails

**Solutions:**
- Ensure sensor is awake (LED blinks when cover removed)
- Battery level sufficient (>20%)
- No other apps connected to sensor
- Restart PlantPal
- Restart Bluetooth on phone

#### Wrong Sensor Paired

**To unpair:**
1. Go to plant detail page
2. Long-press on sensor section
3. Select "Unpair Sensor"
4. Confirm
5. Start pairing process again

## Using the Sensor

### Inserting in Soil

**Correct insertion:**
1. Insert vertically into soil
2. Push down until metal probes fully covered
3. Top white part should be visible above soil
4. Ensure firm soil contact (not loose/airy)
5. Avoid rocks or roots blocking probes

**Depth**: Insert completely - only white top visible

**Position**:
- Close to plant roots
- Not touching pot edges
- Not in direct water stream (if you pour directly)

### Reading Sensor Data

#### Manual Reading

1. Open plant detail page
2. Tap **Refresh** icon in Sensor Data section
3. Wait 3-5 seconds for data
4. View current readings

#### Automatic Polling

PlantPal automatically reads sensors at intervals:

1. Go to **Settings**
2. Set "Polling Interval" (default: 1 hour)
3. Options: 1, 2, 4, 6, 12, or 24 hours
4. Tap "Save Settings"

**Note**: Shorter intervals = more battery usage (both sensor and phone)

#### Data Displayed

- **Soil Moisture**: 0-100%
  - 0-20%: Very dry (red indicator)
  - 20-40%: Dry (yellow indicator)
  - 40-100%: Adequate (green indicator)

- **Temperature**: Celsius
  - Soil temperature (not air)
  - Affected by room temp and watering

- **Light**: Lux
  - 0-500: Very low light
  - 500-5000: Indirect light
  - 5000-15000: Bright indirect
  - 15000+: Direct sunlight

- **Conductivity**: µS/cm
  - 0-300: Very low fertility
  - 300-800: Moderate
  - 800-2000: High fertility

### Understanding the Readings

#### Soil Moisture

**What it means:**
- Percentage of water in soil
- Measured by electrical capacitance
- Affected by soil type

**Typical ranges by plant type:**
- Cacti/Succulents: 10-30%
- Tropical plants: 40-60%
- Ferns: 60-80%

**When to water:**
- Check plant's care requirements
- Water when below minimum threshold
- Don't just rely on percentage - observe plant

#### Temperature

**What it means:**
- Temperature of soil
- Can differ from air temperature
- Affects root growth

**Typical ranges:**
- Most houseplants: 18-24°C
- Tropical: 20-27°C
- Cool-loving: 15-20°C

**Watch for:**
- Sudden drops (cold draft, AC)
- Sudden spikes (direct sun, heating)
- Consistent extremes (move plant)

#### Light Intensity

**What it means:**
- Light hitting sensor (in lux)
- Changes throughout day
- Indicates light conditions

**Typical ranges:**
- Low light plants: 500-2500 lux
- Medium light: 2500-10000 lux
- High light: 10000-20000+ lux

**Tips:**
- Check at different times of day
- Move plant if consistently low/high
- Supplement with grow lights if needed

#### Soil Conductivity (Fertility)

**What it means:**
- Dissolved minerals in soil
- Indicates fertilizer level
- Not the same as nutrients, but related

**Typical ranges:**
- Low: 0-300 (needs fertilizer)
- Medium: 300-800 (adequate)
- High: 800-2000 (well-fertilized)

**Management:**
- Fertilize when low
- Flush soil if very high (>1500)
- Depends on plant species

## Maintenance

### Battery Replacement

**When to replace:**
- Low battery warning in app
- LED doesn't blink when cover removed
- Erratic readings
- Cannot connect to sensor

**How to replace:**
1. Twist battery cover counterclockwise
2. Remove old CR2032 battery
3. Insert new battery (+ side up)
4. Twist cover clockwise to close
5. Sensor should blink green

**Battery life**: 6-12 months typical

### Cleaning the Sensor

**Every 1-2 months:**
1. Remove from soil
2. Wipe metal probes with damp cloth
3. Remove dirt buildup
4. Dry completely before reinserting

**Never:**
- Submerge in water
- Use harsh chemicals
- Scrub aggressively
- Insert when wet

### Calibration

Mi Flora sensors are pre-calibrated. No user calibration needed.

If readings seem off:
1. Clean sensor probes
2. Ensure proper insertion depth
3. Check battery level
4. Compare with another sensor
5. Contact manufacturer if consistently wrong

## Advanced Features

### Historical Data

PlantPal stores all sensor readings:
- Up to 100 most recent per plant
- Automatic cleanup after 90 days
- View trends over time
- Identify patterns

**To view:**
1. Plant detail page
2. Scroll to "Recent Readings" section
3. Tap to see historical chart (future feature)

### Multiple Sensors

You can pair one sensor per plant:
- Ideal for multiple plants
- Each sensor linked to specific plant
- Separate polling schedules
- Independent alerts

**Best practices:**
- Label sensors physically (stickers)
- Note MAC addresses for reference
- Replace batteries on schedule

### Mock Sensor Mode

For testing without hardware:

1. **Settings** > "Mock Sensor Mode"
2. Enable toggle
3. Refresh sensor data on any plant
4. Realistic random data generated

**When to use:**
- App development/testing
- Before purchasing sensor
- Sensor battery dead temporarily

## Technical Specifications

### Bluetooth Protocol

- **Technology**: Bluetooth Low Energy 4.1
- **Range**: 3-10 meters (ideal: 3-5m)
- **Frequency**: 2.4 GHz
- **Service UUID**: `00001204-0000-1000-8000-00805f9b34fb`

### Measurement Specifications

| Parameter | Range | Accuracy | Resolution |
|-----------|-------|----------|------------|
| Moisture | 0-100% | ±5% | 1% |
| Temperature | -15 to 50°C | ±0.5°C | 0.1°C |
| Light | 0-100000 lux | ±100 lux | 1 lux |
| Conductivity | 0-2000 µS/cm | ±50 µS/cm | 1 µS/cm |

### Physical

- **Size**: 122mm × 35mm × 12mm
- **Weight**: 25g (with battery)
- **Material**: ABS plastic
- **Water resistance**: IP55 (splash-proof, not waterproof)
- **Operating temp**: 0-50°C

## FAQ

**Q: How long does the battery last?**
A: 6-12 months with hourly readings. Daily readings can extend to 12-18 months.

**Q: Can I use it outdoors?**
A: Yes, but:
- Keep within Bluetooth range
- Protect from heavy rain
- Avoid freezing temperatures
- Battery drains faster in cold

**Q: How many plants can I monitor?**
A: As many as you have sensors. Each plant gets one sensor.

**Q: Does it work with other apps?**
A: Yes, Mi Flora sensors work with multiple apps simultaneously.

**Q: Can I share one sensor between plants?**
A: Not recommended. Removing/reinserting stresses plants and sensor.

**Q: What if readings seem wrong?**
A: Clean probes, check battery, ensure proper insertion, verify soil contact.

**Q: My sensor won't connect anymore.**
A: Try: replace battery, wake sensor, restart Bluetooth, unpair and re-pair.

## Support

For sensor hardware issues:
- **Xiaomi Support**: [https://www.mi.com/service](https://www.mi.com/service)
- **Warranty**: Typically 1 year from purchase

For PlantPal app issues:
- **App Support**: See main [README](../README.md)
- **GitHub Issues**: [Report a bug]

---

**Happy monitoring!** 🌱📊
