import re
with open('app/build.gradle.kts', 'r') as f:
    content = f.read()

replacement = """        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }"""

content = re.sub(
    r'        release \{\n            isMinifyEnabled = true\n            isShrinkResources = true\n            proguardFiles\(getDefaultProguardFile\("proguard-android-optimize\.txt"\), "proguard-rules\.pro"\)\n        \}',
    """        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }""",
    content
)

with open('app/build.gradle.kts', 'w') as f:
    f.write(content)
