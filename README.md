<!--
<p align="center">
  <img src="docs/screenshot.png" alt="Session Tool screenshot" width="900">
</p>
-->

# Session Tool

### Your campaigns, your chaos, beautifully organized.

Session Tool is a desktop app for game masters who have enough lore, NPCs, plot twists, and suspiciously specific tavern names to keep track of.

The project is currently **focused on Masks: A New Generation**, with features and workflows designed around running Masks campaigns. The goal is to grow Session Tool into a more general tabletop campaign tool, with support for additional systems and games in the future.

Organize your **campaigns**, **sessions**, **notes**, and **tags** in one place, so you can spend less time digging through files and more time making questionable decisions for your players.

## Features

### Campaigns

Keep your campaigns neatly separated.

- Create and manage multiple campaigns
- See all sessions belonging to a campaign
- Jump straight into the latest session
- Keep campaign-specific tags and notes together

### Sessions

Every adventure deserves its own chapter.

- Create new sessions with a date and sequence number
- Browse previous sessions
- Quickly return to the point where your party left off
- Add notes directly to the currently active session

### Notes

Because "I'll remember that" is not a reliable data storage format.

- Write down ideas, reminders, events, NPC details, and table chaos
- Search through note content
- Filter notes using tags
- Edit or delete notes
- Give important notes their own colors
- Use lightweight Markdown-style formatting

#### Text Formatting

Session Tool supports simple formatting for notes:

| Syntax | Result |
|---|---|
| `**text**` | **Bold text** |
| `__text__` | *Italic text* |
| `%%text%%` | Large, bold text |

Plain text is supported as usual.

The formatting is intentionally kept simple rather than implementing full Markdown, focusing on the styles that are useful while writing and reading notes during a session.

### Tags

Keep the chaos organized with campaign-specific tags.

Use them for things like:

`NPC` · `Quest` · `Location` · `Loot` · `Lore` · `Important` · `Gay Wizard Drama`

The last one is, of course, optional.

### Campaign Stats

Get an overview of your campaign with statistics for:

- Sessions
- Notes
- Tags
- Words written

There is also a Power Generator for completely serious and scientifically valid superpower inspiration.

> **Ability:** Summon one inexplicably attractive skeleton.  
> **Description:** Somehow worse at flirting than they are at dying.

## Local & Portable

Campaign data is stored **locally as JSON files**.

No account, no cloud service, and no mysterious server deciding the fate of your campaign.

Markdown is supported for **import and export**, making it easy to move campaign content in and out of Session Tool.

You can import and export:

- Campaigns
- Sessions
- Notes

Your campaign stays yours.

## Getting Started

Session Tool requires **Java 25**.

From the project directory, run:

```bash
./mvnw clean javafx:run
```

## Tech

Built with:

- Java 25
- JavaFX
- Maven
- JSON-based local storage
- Markdown import/export

## Made for tabletop chaos

Session Tool is built around a simple idea:

**Your campaign should be easy to manage, but still feel like yours.**

Right now, that means **Masks: A New Generation**. In the future, the plan is to expand beyond Masks and support more tabletop systems while keeping the same simple workflow.

Whether you're running a superhero drama, a fantasy epic, a deeply unserious one-shot, or a campaign where three sessions somehow became a romance subplot, Session Tool keeps the notes together.

**Less digging through files. More rolling dice.**