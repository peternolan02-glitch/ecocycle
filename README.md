# EcoCycle (SDG 12: Responsible Consumption & Production)

Module: Object Oriented Programming (NCI Year 2)  
UN SDG: Goal 12 (Responsible Consumption and Production)

## Team Members

Section A (Waste & Recycling Tracker): Jamie Stackpoole  
Section B (Carbon Footprint Logger): Valentin Gabriel Luchian  
Section C (Reuse Marketplace): Peter Nolan  

## Project Structure

```text
src/
  ecocycle/
    AppTheme.java
    EcoCycleApp.java
    ImpactCalculable.java
    MainMenuGUI.java
    RecordIO.java
    Tradable.java
  footprint/
    CarbonActivity.java
    FootprintManager.java
    FootprintMenuGUI.java
  marketplace/
    Listing.java
    MarketplaceManager.java
    MarketplaceMenuGUI.java
  recycling/
    RecycleMenuGUI.java
    Waste.java
    WasteManager.java
```

`ecocycle`: Main menu and app launcher (`EcoCycleApp` / `MainMenuGUI`), shared theme (`AppTheme`), file helper (`RecordIO`), and the `ImpactCalculable` and `Tradable` interfaces.

`recycling`: Household waste logging and recycling guidance (Section A). `Waste.java` contains the abstract waste base and its recyclable and organic implementations, keeping the related types together.

`footprint`: Transport and energy carbon footprint logger (Section B), with activity search and deletion, impact totals, weekly goal tracking, and file save/load.

`marketplace`: Reuse noticeboard (Section C) for donating and swapping unwanted items. `Listing.java` contains the abstract listing base and its donation and swap implementations. Listings support add, search, claim, delete, 30-day expiry, statistics, and file save/load.

## Features

- Shared Swing main menu and consistent application theme.
- Separate in-memory managers for each section, with data retained while moving between screens.
- Polymorphic impact/trading behavior implemented through the shared interfaces and abstract base classes.
- Automatic record IDs and text-file persistence.
- Search, display, delete, totals, and report views in each section.

## Data Files

Saved records are stored relative to the project directory:

- `data/waste.txt`
- `data/footprint.txt`
- `data/marketplace.txt`

The data directory is created automatically when a section saves its first file.

## How to Run

1. Open the project folder in NetBeans.
2. Ensure the project is configured to use Java 11.
3. Press Run Project (Play button) to launch `ecocycle.EcoCycleApp` and open the Main Menu.
4. A section GUI can also be run directly from its menu class, such as `RecycleMenuGUI`, `FootprintMenuGUI`, or `MarketplaceMenuGUI`, where supported.
