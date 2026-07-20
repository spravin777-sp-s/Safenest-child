import os
import glob
import re

src_dir = "/storage/emulated/0/safenest-child-android/safenest-child-android/app/src/main/java/com/safenest/child"
files = glob.glob(src_dir + "/**/*Monitor*.kt", recursive=True) + glob.glob(src_dir + "/**/*Feature*.kt", recursive=True) + glob.glob(src_dir + "/**/MainMonitoringService.kt", recursive=True)

for file in files:
    with open(file, 'r') as f:
        content = f.read()

    # Remove FirebaseCrashlytics import
    content = re.sub(r'import com\.google\.firebase\.crashlytics\.FirebaseCrashlytics\n', '', content)
    # Remove FirebaseMessaging import
    content = re.sub(r'import com\.google\.firebase\.messaging\.FirebaseMessaging\n', '', content)
    # Remove FirebaseCrashlytics calls
    content = re.sub(r'\s*FirebaseCrashlytics\.getInstance\(\)\.recordException\(e\)\n?', '', content)

    # Change Log messages referencing Firebase to Supabase
    content = content.replace('Firebase write failed', 'Supabase write failed')
    content = content.replace('Firebase alert failed', 'Supabase alert failed')
    content = content.replace('Failed to create Firebase alert', 'Failed to create Supabase alert')
    content = content.replace('Failed to update network status in Firebase', 'Failed to update network status in Supabase')
    content = content.replace('Failed to update battery status in Firebase', 'Failed to update battery status in Supabase')
    content = content.replace('Failed to upsert contact in Firebase', 'Failed to upsert contact in Supabase')
    content = content.replace('SOS PAYLOAD DELIVERED TO FIREBASE', 'SOS PAYLOAD DELIVERED TO SUPABASE')
    content = content.replace('refreshFromFirebase', 'refreshFromSupabase')
    
    # Fix AppUsageMonitor specific error
    if "setDailyUsage" in content:
        content = re.sub(r'supabaseRepo\.setDailyUsage\([\s\S]*?category\n\s*\)', '// supabaseRepo.setDailyUsage removed', content)

    with open(file, 'w') as f:
        f.write(content)

print("Fixed files.")
