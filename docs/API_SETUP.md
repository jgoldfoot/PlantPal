# Claude API Setup Guide

This guide will help you obtain and configure your Claude API key for PlantPal.

## What is Claude API?

Claude is Anthropic's advanced AI assistant that powers PlantPal's:
- Plant species identification from photos
- Automatic research of plant care requirements
- Intelligent care recommendations based on species

## Getting Your API Key

### Step 1: Create an Anthropic Account

1. Visit [https://console.anthropic.com/](https://console.anthropic.com/)
2. Click "Sign Up" if you don't have an account
3. Complete the registration process
4. Verify your email address

### Step 2: Set Up Billing (Required)

⚠️ **Important**: The Claude API requires billing to be configured, even for low usage.

1. Log in to the [Anthropic Console](https://console.anthropic.com/)
2. Navigate to **Settings** > **Billing**
3. Add a payment method (credit/debit card)
4. Set up a usage limit to control costs:
   - Recommended for PlantPal: $5-10/month
   - Typical personal use: $1-3/month
5. Review and accept the pricing terms

### Step 3: Generate an API Key

1. In the Anthropic Console, navigate to **API Keys**
2. Click **"Create Key"** or **"New API Key"**
3. Give your key a descriptive name (e.g., "PlantPal Android App")
4. **Important**: Copy the key immediately - it will only be shown once!
   - Format: `sk-ant-api03-...` (long string of characters)
5. Store the key securely (password manager recommended)

### Step 4: Configure PlantPal

#### Method 1: Through the App (Recommended)

1. Open PlantPal on your Android device
2. Tap the **Settings** icon (gear) in the top-right
3. Scroll to "AI Configuration" section
4. Tap on the **"Claude API Key"** field
5. Paste your API key (long press > Paste)
6. Tap the **"Save Settings"** button at the bottom
7. You should see "Settings saved successfully"

#### Method 2: Manual Configuration (Advanced)

If you need to configure the key programmatically or during testing:

```kotlin
// In your code or test setup
val preferencesManager = PreferencesManager(context)
preferencesManager.setClaudeApiKey("sk-ant-api03-YOUR_KEY_HERE")
```

## Verifying Your Setup

### Test Plant Identification

1. Add a new plant in PlantPal
2. Take or select a photo of a plant
3. Enter any name
4. The app will attempt to identify the species
5. If configured correctly, you'll see the identified species name

### Test Care Research

1. Add a new plant
2. Manually enter a species name (e.g., "Monstera Deliciosa")
3. Tap "Save Plant"
4. You should see "Researching care requirements with AI..."
5. Within 5-10 seconds, care details should appear

## Understanding API Costs

### Pricing (as of 2024)

Claude API pricing is token-based:
- **Claude 3.5 Sonnet** (used by PlantPal):
  - Input: $3 per million tokens
  - Output: $15 per million tokens

### Typical PlantPal Usage

| Action | Tokens Used | Estimated Cost |
|--------|-------------|----------------|
| Plant identification | ~200-300 | $0.001 |
| Care research | ~1,500-2,000 | $0.005-0.01 |
| Monthly (10 plants) | ~20,000 | $0.10-0.15 |

**Bottom line**: Expect $1-3/month for typical personal use.

### Cost Control Tips

1. **Set Usage Limits**
   - Configure in Anthropic Console > Billing
   - Set monthly spend limit (e.g., $10)
   - Receive alerts at 50%, 75%, 90% of limit

2. **Use Mock Mode for Testing**
   - Enable "Mock Sensor Mode" in Settings
   - Prevents API calls during development/testing
   - All features work with simulated data

3. **Manual Species Entry**
   - If you know the species, type it manually
   - Skips identification API call
   - Research still happens but uses fewer tokens

4. **Monitor Usage**
   - Check Anthropic Console regularly
   - View detailed usage statistics
   - Identify any unexpected spikes

## Security Best Practices

### Protecting Your API Key

✅ **DO:**
- Store in password manager
- Use Android's DataStore (app does this automatically)
- Rotate keys periodically (every 3-6 months)
- Set usage limits in Anthropic Console
- Delete unused keys

❌ **DON'T:**
- Share your API key with anyone
- Commit keys to version control
- Post keys in public forums/chats
- Use the same key across multiple apps
- Store in plain text files

### Key Rotation

If you need to rotate your API key:

1. Generate a new key in Anthropic Console
2. Update PlantPal with new key via Settings
3. Test that new key works
4. Delete old key from Anthropic Console

### If Your Key is Compromised

1. **Immediately** delete the key in Anthropic Console
2. Generate a new key
3. Update PlantPal
4. Review recent API usage for suspicious activity
5. Check billing for unexpected charges
6. Contact Anthropic support if needed

## Troubleshooting

### Error: "Invalid API Key"

**Causes:**
- Key not entered correctly (missing characters)
- Extra spaces before/after key
- Key was deleted in Anthropic Console

**Solutions:**
- Copy key again from Anthropic Console
- Ensure no spaces before/after
- Generate new key if old one was deleted

### Error: "Quota Exceeded"

**Causes:**
- Monthly usage limit reached
- Billing not configured
- Payment method declined

**Solutions:**
- Check Anthropic Console > Billing
- Verify payment method is valid
- Increase usage limit if needed
- Wait until next billing cycle

### Error: "Network Request Failed"

**Causes:**
- No internet connection
- Firewall blocking API calls
- VPN interference

**Solutions:**
- Check internet connectivity
- Disable VPN temporarily
- Check firewall settings
- Try on different network (WiFi vs cellular)

### API Calls Are Slow

**Causes:**
- Poor internet connection
- API server congestion (rare)
- Large image files for identification

**Solutions:**
- Check internet speed
- Compress photos before uploading
- Try again later
- Use manual species entry as alternative

## Advanced Configuration

### Custom API Endpoints (Future)

PlantPal currently uses the official Anthropic API endpoint. Future versions may support:
- Self-hosted Claude deployments
- Alternative AI providers
- Custom model selection

### Rate Limiting

PlantPal implements sensible rate limiting:
- Max 1 identification request per 5 seconds
- Max 1 care research per plant add
- Caching of previous research results

No additional configuration needed.

## Support Resources

### Official Documentation
- [Anthropic API Docs](https://docs.anthropic.com/)
- [Claude API Reference](https://docs.anthropic.com/claude/reference)
- [Pricing Information](https://www.anthropic.com/pricing)

### PlantPal Support
- [Main README](../README.md)
- [Sensor Setup Guide](SENSOR_SETUP.md)
- [GitHub Issues](https://github.com/your-repo/issues)

### Getting Help

If you encounter issues:

1. Check this guide's Troubleshooting section
2. Review error messages in the app
3. Check Anthropic Console for API status
4. File an issue on GitHub with:
   - Error message
   - Steps to reproduce
   - Android version
   - PlantPal version

---

**Ready to use AI-powered plant care!** 🌿🤖
