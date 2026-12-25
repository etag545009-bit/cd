# Crop Doctor — Design System Specification 🎨

This document defines the visual design system, aesthetic standards, and UI architecture for the **Crop Doctor** Android application.

---

## 1. Brand Identity & Logo

* **Emblem:** A dedicated plant doctor character featuring a vibrant green leaf head, wearing a physician's white-and-green coat, a leaf-crafted stethoscope, and an ear-of-corn tie.
* **Symbolism:** Represents agricultural expertise, scientific pathology, and personal care for plant health.
* **Tagline:** *"Grow Better, Harvest More"*
* **App Icon:** Configured with adaptive icon layers (`ic_launcher.xml` and `ic_launcher_round.xml`) centered on a crisp `#FFFFFF` background.

---

## 2. Aesthetic Direction & Principles

Crop Doctor adheres to a modern **iOS-inspired clean and minimal aesthetic**:

1. **Light & Airy Canvas:** White and subtle off-white backgrounds (`#F8FAF8`) eliminate visual clutter and ensure photographs of plants remain the central focus.
2. **Agriculture Green Accent:** Fresh, vibrant botanical greens (`#1E824C`, `#27AE60`) represent vitality and organic growth.
3. **Rounded Geometry:** Generous corner radiuses (16.dp to 24.dp) on cards, chips, and modal sheets provide an approachable, polished touch.
4. **Soft Shadows & Subtle Borders:** Thin 1.dp borders (`#E6EAE6`) paired with low tonal elevation maintain depth without heavy drop shadows.
5. **Generous Spacing (8.dp Grid):** Consistent padding and margin tokens maintain visual breathing room across different screen sizes.

---

## 3. Color Palette Tokens

| Token Name | Hex Code | Purpose & Usage |
| :--- | :--- | :--- |
| `CropGreenPrimary` | `#1E824C` | Primary buttons, active tabs, brand headers, key iconography |
| `CropGreenSecondary` | `#27AE60` | Hover states, secondary highlights |
| `CropGreenAccent` | `#2ECC71` | Success states, confidence badges |
| `CropGreenLight` | `#E8F5E9` | Tag pill backgrounds, card highlights, icon container pills |
| `CropGreenDark` | `#145A32` | High-contrast text on green tints |
| `CropBackground` | `#F8FAF8` | Main screen background canvas |
| `CropSurface` | `#FFFFFF` | Card containers, bottom sheets, dialog surfaces |
| `CropCardBorder` | `#E6EAE6` | Outline borders for cards, chips, and text inputs |
| `CropTextPrimary` | `#1A202C` | High-emphasis headers, titles, and body copy |
| `CropTextSecondary` | `#5A6A7E` | Subtitles, section labels, timestamps, metadata |
| `CropTextMuted` | `#8C9BAE` | Search placeholders, inactive icons |
| `CropError` | `#E53935` | Destructive delete actions, critical warnings |

---

## 4. Typography Hierarchy

* **App Title / Brand:** 20.sp–24.sp Bold (`FontWeight.Bold`, `CropTextPrimary`)
* **Section Headers:** 18.sp–20.sp Bold (`FontWeight.Bold`)
* **Record Card Titles:** 16.sp Bold (`FontWeight.Bold`)
* **Form Labels & Subtitles:** 14.sp Semi-Bold / Medium (`CropTextSecondary`)
* **Body / Descriptions:** 14.sp Regular with 20.sp line-height for readability
* **Pill Chips & Badges:** 11.sp–13.sp Semi-Bold with tight horizontal padding (8.dp–12.dp)

---

## 5. UI Screen Architecture

### 1. Unified Library Main Screen
* **Brand Header:** Official character logo, app title, tagline, and settings gear.
* **Instant Search Field:** Rounded search bar with leading magnifying glass and animated clear icon.
* **Filter & Sort Control Strip:** Compact pill buttons with active state color shifts and layout toggling.
* **Record Cards:** 68.dp rounded thumbnail on the left, disease & crop details in the center, and a subtle chevron right navigation indicator.
* **Bottom Status Bar:** Floats above the system navigation bar, showing network connection state, pending upload queue count, and total library records.
* **Floating Action Button:** Bold green 58.dp circular button with `+` icon positioned at the bottom right.

### 2. Add / Edit Record Screen
* **Hero Photo Dropzone:** 170.dp preview card allowing both camera capture and multi-photo gallery selection.
* **AI Pathologist Auto-Fill Banner:** One-tap Gemini vision diagnosis triggers instant analysis of leaf images and fills form fields.
* **Structured Inputs:** Dedicated fields for Crop Name, Disease Name, Title, Symptoms, Treatment, Experiment Notes, and Results.
* **Suggestion Chips:** Rapid selection for common crops (Tomato, Wheat, Cotton, Potato, etc.) and diseases (Fungus, Insect, Virus, Bacteria, etc.).

### 3. Record Details Screen
* **Hero Visual:** Full-width rounded card displaying the main plant photograph.
* **Tag Badges:** Rounded green chips for Crop and Disease category.
* **Information Cards:** Distinct sections for Description, Symptoms, Experiment, Treatment, and Results.
* **Photo Carousel:** Horizontal scroll of attached photographs with click-to-enlarge support.
* **Sticky Action Row:** Clean buttons for View Image, Edit Record, and Delete Record (with confirmation dialog).

### 4. Interactive Bottom Sheets & Overlays
* **Filter Records Sheet:** Interactive chips for Crop, Disease, Date range dropdown, and Status toggles with Reset/Apply actions.
* **Sort Sheet:** Radio button selection for A–Z, Z–A, Newest, and Oldest.
* **Settings Dialog:** Firebase sync status, Google Sign-In, data export (JSON & CSV), and cache clearing.
* **Full-Screen Photo Viewer:** Immersive black-canvas viewer with smooth zoom and dismiss controls.

---

## 6. Accessibility & Touch Targets

* **Touch Targets:** All interactive controls maintain a minimum of 48.dp touch targets.
* **Edge-to-Edge:** Employs `WindowInsets.statusBars` and `WindowInsets.navigationBars` padding to prevent clipping by system gesture pills or camera notches.
* **High Contrast:** All text tokens meet WCAG AA contrast standards against their background surfaces.
