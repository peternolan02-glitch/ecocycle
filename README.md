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
    ImpactCalculable.java
    MainMenuGUI.java
    RecordIO.java
    Tradable.java
  footprint/
    CarbonActivity.java
    FootprintManager.java
    FootprintMenuGUI.java
  marketplace/
    DonationListing.java
    Listing.java
    MarketplaceManager.java
    MarketplaceMenuGUI.java
    SwapListing.java
  recycling/
    OrganicWaste.java
    RecyclableWaste.java
    RecycleMenuGUI.java
    Waste.java
    WasteManager.java
```

`ecocycle`: Main menu and app launcher (`MainMenuGUI` / `EcoCycleApp`), shared theme (`AppTheme`), file helper (`RecordIO`), and interfaces (`ImpactCalculable`, `Tradable`).  
`recycling`: Household waste logging and recycling guidance (Section A).  
`footprint`: Transport and energy carbon footprint logger with weekly goal tracking and file save/load (Section B).  
`marketplace`: Reuse noticeboard for donating and swapping unwanted items, with `ArrayList` add/search/claim/delete, 30 day expiry, stats, and file save/load (Section C).  

## How to Run

1. Open the project folder in NetBeans.
2. Press Run Project (Play button) to launch `ecocycle.EcoCycleApp` and open the Main Menu.
3. You can also right click `MarketplaceMenuGUI.java` (or `FootprintMenuGUI.java`) and pick Run File to open a section on its own.
