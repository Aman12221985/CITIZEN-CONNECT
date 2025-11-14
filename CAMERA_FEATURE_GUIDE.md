# 📸 Camera & Gallery Feature - CitizenConnect

## ✨ New Feature Added!

Users can now capture photos directly from camera OR select from gallery when submitting complaints!

---

## 🎯 How It Works

### User Experience:

1. **User clicks "Add Photo"**
   
2. **System checks camera permission**
   - If not granted → Requests permission
   - If granted → Shows chooser

3. **Chooser Dialog Appears**
   ```
   ┌─────────────────────────┐
   │   Select Image Source   │
   ├─────────────────────────┤
   │   📷 Camera             │
   │   🖼️  Gallery            │
   └─────────────────────────┘
   ```

4. **User selects option:**
   - **Camera** → Opens camera app to capture photo
   - **Gallery** → Opens gallery to select existing photo

5. **Photo captured/selected**
   - Preview shown in app
   - Ready to upload with complaint

---

## 🔧 Technical Implementation

### Files Modified:

#### 1. **ImagePickerUtils.kt**
Added three new methods:
- `createCameraIntent()` - Creates camera capture intent
- `createImageChooserIntent()` - Creates chooser with both options
- `createImageFile()` - Creates temporary file for camera photo

#### 2. **ReportActivity.kt**
Enhanced functionality:
- Added `cameraImageUri` variable to track camera captures
- Updated `imagePickerLauncher` to handle both sources
- Enhanced permission handling for camera
- Modified `openImagePicker()` to show chooser

---

## 📱 User Flow Examples

### Scenario 1: Capture New Photo
```
1. Click "Add Photo"
2. Select "Camera"
3. Take photo of pothole
4. Photo appears in preview
5. Submit complaint
```

### Scenario 2: Select Existing Photo
```
1. Click "Add Photo"
2. Select "Gallery"
3. Browse and pick photo
4. Photo appears in preview
5. Submit complaint
```

### Scenario 3: Change Photo
```
1. Photo already selected
2. Click "Change Photo"
3. Choose different source
4. New photo replaces old one
```

---

## 🔐 Permissions

### Required Permissions:
- ✅ **CAMERA** - Already declared in AndroidManifest
- ✅ **READ_EXTERNAL_STORAGE** - Already declared
- ✅ **READ_MEDIA_IMAGES** - Already declared (Android 13+)

### Permission Flow:
```
User clicks Add Photo
  ↓
Check CAMERA permission
  ↓
If NOT granted → Request permission
  ↓
If GRANTED → Show chooser
```

---

## 📂 File Storage

### Camera Images:
- **Location**: App cache directory
- **Naming**: `complaint_image_[timestamp].jpg`
- **Lifecycle**: Temporary (cleared when upload completes)
- **Example**: `complaint_image_1699702345678.jpg`

### Gallery Images:
- **Location**: User's gallery (content:// URI)
- **Access**: Via ContentResolver
- **Conversion**: Copied to temp file for upload

---

## 🎨 UI Updates

### Photo Button States:

**Initial State:**
```
┌─────────────────┐
│   📷 Add Photo   │
└─────────────────┘
```

**After Selection:**
```
┌─────────────────────┐
│  [Photo Preview]     │
│                      │
│ 🔄 Change Photo      │
│ ❌ Remove Photo      │
└─────────────────────┘
```

---

## 🐛 Error Handling

### Common Issues & Solutions:

#### Issue: "Camera permission denied"
**Solution**: App requests permission automatically

#### Issue: "Photo not appearing"
**Solution**: Proper URI handling for both sources

#### Issue: "Upload failed"
**Solution**: Enhanced error logging and temp file management

---

## 📊 Comparison

### Before:
- ❌ Only gallery selection
- ❌ Can't take photos directly
- ❌ Less convenient

### After:
- ✅ Camera + Gallery options
- ✅ Direct photo capture
- ✅ One-tap convenience
- ✅ Better user experience

---

## 🎓 For Presentation

### Demo Points:

1. **Show chooser dialog**
   - "User can choose between camera and gallery"

2. **Capture live photo**
   - "Take photo of [object] right now"
   - "Photo appears instantly in preview"

3. **Highlight convenience**
   - "No need to take photo first, then select"
   - "Everything in one flow"

4. **Show both options work**
   - Camera capture → Upload
   - Gallery selection → Upload

---

## 🚀 Testing Instructions

### Test Camera Feature:
```
1. Open Submit Complaint
2. Click "Add Photo"
3. Select "Camera" from chooser
4. Take a photo
5. Verify photo appears in preview
6. Submit complaint
7. Check photo uploaded successfully
```

### Test Gallery Feature:
```
1. Open Submit Complaint
2. Click "Add Photo"
3. Select "Gallery" from chooser
4. Pick an existing photo
5. Verify photo appears in preview
6. Submit complaint
7. Check photo uploaded successfully
```

### Test Permission Flow:
```
1. Uninstall app (to reset permissions)
2. Reinstall app
3. Click "Add Photo"
4. Verify permission dialog appears
5. Grant permission
6. Verify chooser appears
```

---

## 💡 Benefits

### For Users:
✅ Instant photo capture
✅ No app switching needed
✅ Faster complaint submission
✅ Better evidence collection

### For Evidence Quality:
✅ Fresh photos (better lighting, angles)
✅ Real-time issue documentation
✅ Higher resolution captures
✅ Geo-tagged photos (if location enabled)

---

## 🔮 Future Enhancements

Possible additions:
1. **Video Capture** - Record short videos
2. **Multiple Photos** - Upload 2-3 images per complaint
3. **Photo Editing** - Crop, rotate, annotate
4. **Compression** - Auto-compress large images
5. **Preview Grid** - Show multiple photo previews

---

## ✅ Checklist

Feature Implementation:
- [x] Camera intent created
- [x] Gallery intent created
- [x] Chooser dialog implemented
- [x] Permission handling added
- [x] File provider configured
- [x] URI handling for both sources
- [x] Error handling & logging
- [x] UI updates for both flows

Ready for production! ✨

---

## 📝 Code Summary

### Key Changes:

**ImagePickerUtils.kt:**
```kotlin
// New: Camera + Gallery chooser
fun createImageChooserIntent(context: Context): Pair<Intent, Uri?>

// New: Camera intent
fun createCameraIntent(context: Context): Pair<Intent, Uri>

// New: Temp file creation
private fun createImageFile(context: Context): File
```

**ReportActivity.kt:**
```kotlin
// New: Track camera URI
private var cameraImageUri: Uri? = null

// Enhanced: Handle both sources
imagePickerLauncher = registerForActivityResult(...) {
    selectedImageUri = data?.data ?: cameraImageUri
}

// Enhanced: Show chooser
private fun openImagePicker() {
    val (chooserIntent, cameraUri) = 
        ImagePickerUtils.createImageChooserIntent(this)
    imagePickerLauncher.launch(chooserIntent)
}
```

---

**Camera & Gallery feature is now live! 📸🎉**

Users can capture photos on-the-spot or select from their gallery - all in one seamless flow!
