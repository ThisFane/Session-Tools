package art.merls.sessiontoolmaven.ui;

import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.data.Note;
import art.merls.sessiontoolmaven.data.Session;
import art.merls.sessiontoolmaven.data.Tag;

import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Holds all computed statistics for a Campaign.
 * Use {@link #fromCampaign(Campaign)} to calculate stats from a Campaign object.
 */
public class CampaignStats {

    public String campaignName;
    public int totalSessions;
    public int totalNotes;
    public int totalTags;
    public int totalWordCount;
    public int untaggedNotes;
    public double untaggedPercentage;

    public List<TagCount> tagCounts;
    public List<ActivityPoint> activityWeekly;
    public List<ActivityPoint> activityMonthly;
    public List<SessionNoteCount> notesPerSession;

    public double avgNotesPerSession;
    public double avgWordsPerNote;

    public LocalDateTime firstSessionDate;
    public LocalDateTime lastSessionDate;
    public LocalDateTime firstNoteDate;
    public LocalDateTime lastNoteDate;

    /**
     * Returns an empty stats object when the campaign is null or has no sessions.
     */
    public static CampaignStats empty(String campaignName) {
        CampaignStats stats = new CampaignStats();
        stats.campaignName = campaignName != null ? campaignName : "";
        stats.totalSessions = 0;
        stats.totalNotes = 0;
        stats.totalTags = 0;
        stats.totalWordCount = 0;
        stats.untaggedNotes = 0;
        stats.untaggedPercentage = 0.0;
        stats.tagCounts = Collections.emptyList();
        stats.activityWeekly = Collections.emptyList();
        stats.activityMonthly = Collections.emptyList();
        stats.notesPerSession = Collections.emptyList();
        stats.avgNotesPerSession = 0.0;
        stats.avgWordsPerNote = 0.0;
        return stats;
    }

    /**
     * Computes all statistics from a Campaign object.
     * Returns an empty stats object if the campaign is null or has no sessions.
     */
    public static CampaignStats fromCampaign(Campaign campaign) {
        if (campaign == null || campaign.getSessions() == null || campaign.getSessions().isEmpty()) {
            return empty(campaign != null ? campaign.getName() : null);
        }

        CampaignStats stats = new CampaignStats();
        stats.campaignName = campaign.getName();

        List<Session> sessions = campaign.getSessions();
        stats.totalSessions = sessions.size();

        // Collect all notes
        List<Note> allNotes = new ArrayList<>();
        for (Session session : sessions) {
            if (session.getNotes() != null) {
                allNotes.addAll(session.getNotes());
            }
        }
        stats.totalNotes = allNotes.size();

        // Collect all unique tags from notes
        Set<Tag> allTags = new HashSet<>();
        for (Note note : allNotes) {
            if (note.getTags() != null) {
                allTags.addAll(note.getTags());
            }
        }
        stats.totalTags = allTags.size();

        // Word count and untagged notes
        int wordCount = 0;
        int untagged = 0;
        for (Note note : allNotes) {
            String content = note.getContent();
            if (content != null && !content.trim().isEmpty()) {
                wordCount += content.trim().split("\\s+").length;
            }
            if (note.getTags() == null || note.getTags().isEmpty()) {
                untagged++;
            }
        }
        stats.totalWordCount = wordCount;
        stats.untaggedNotes = untagged;
        stats.untaggedPercentage = allNotes.isEmpty() ? 0.0 : (double) untagged / allNotes.size() * 100.0;

        // Tag frequency counts (sorted descending)
        Map<String, Integer> tagFreq = new HashMap<>();
        for (Note note : allNotes) {
            if (note.getTags() != null) {
                for (Tag tag : note.getTags()) {
                    String name = tag.getName();
                    if (name != null) {
                        tagFreq.merge(name, 1, Integer::sum);
                    }
                }
            }
        }
        stats.tagCounts = tagFreq.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .map(e -> new TagCount(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        // Activity over time - weekly
        stats.activityWeekly = computeActivity(sessions, allNotes, true);

        // Activity over time - monthly
        stats.activityMonthly = computeActivity(sessions, allNotes, false);

        // Notes per session (in session order)
        stats.notesPerSession = new ArrayList<>();
        for (int i = 0; i < sessions.size(); i++) {
            Session s = sessions.get(i);
            int count = s.getNotes() != null ? s.getNotes().size() : 0;
            stats.notesPerSession.add(new SessionNoteCount(i, count));
        }

        // Averages
        stats.avgNotesPerSession = sessions.isEmpty() ? 0.0 : (double) allNotes.size() / sessions.size();
        stats.avgWordsPerNote = allNotes.isEmpty() ? 0.0 : (double) wordCount / allNotes.size();

        // Date ranges for sessions
        LocalDateTime firstSession = null;
        LocalDateTime lastSession = null;
        for (Session s : sessions) {
            LocalDateTime dt = s.getDate();
            if (dt != null) {
                if (firstSession == null || dt.isBefore(firstSession)) firstSession = dt;
                if (lastSession == null || dt.isAfter(lastSession)) lastSession = dt;
            }
        }
        stats.firstSessionDate = firstSession;
        stats.lastSessionDate = lastSession;

        // Date ranges for notes
        LocalDateTime firstNote = null;
        LocalDateTime lastNote = null;
        for (Note note : allNotes) {
            LocalDateTime dt = note.getTime();
            if (dt != null) {
                if (firstNote == null || dt.isBefore(firstNote)) firstNote = dt;
                if (lastNote == null || dt.isAfter(lastNote)) lastNote = dt;
            }
        }
        stats.firstNoteDate = firstNote;
        stats.lastNoteDate = lastNote;

        return stats;
    }

    private static List<ActivityPoint> computeActivity(List<Session> sessions, List<Note> allNotes, boolean weekly) {
        if (sessions.isEmpty()) return Collections.emptyList();

        // Group sessions and notes by week or month
        Map<String, int[]> buckets = new LinkedHashMap<>(); // key -> [sessionCount, noteCount]

        WeekFields wf = WeekFields.of(Locale.getDefault());

        for (Session s : sessions) {
            LocalDateTime dt = s.getDate();
            if (dt == null) continue;
            String key;
            if (weekly) {
                int week = dt.get(wf.weekOfWeekBasedYear());
                key = dt.getYear() + "-W" + String.format("%02d", week);
            } else {
                key = dt.getYear() + "-" + String.format("%02d", dt.getMonthValue());
            }
            buckets.computeIfAbsent(key, k -> new int[2]);
            buckets.get(key)[0]++;
        }

        for (Note note : allNotes) {
            LocalDateTime dt = note.getTime();
            if (dt == null) continue;
            String key;
            if (weekly) {
                int week = dt.get(wf.weekOfWeekBasedYear());
                key = dt.getYear() + "-W" + String.format("%02d", week);
            } else {
                key = dt.getYear() + "-" + String.format("%02d", dt.getMonthValue());
            }
            buckets.computeIfAbsent(key, k -> new int[2]);
            buckets.get(key)[1]++;
        }

        return buckets.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new ActivityPoint(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .collect(Collectors.toList());
    }

    // ---- Nested data classes ----

    public static class TagCount {
        public final String tagName;
        public final int count;

        public TagCount(String tagName, int count) {
            this.tagName = tagName;
            this.count = count;
        }
    }

    public static class ActivityPoint {
        public final String period;
        public final int sessions;
        public final int notes;

        public ActivityPoint(String period, int sessions, int notes) {
            this.period = period;
            this.sessions = sessions;
            this.notes = notes;
        }
    }

    public static class SessionNoteCount {
        public final int sessionIndex;
        public final int noteCount;

        public SessionNoteCount(int sessionIndex, int noteCount) {
            this.sessionIndex = sessionIndex;
            this.noteCount = noteCount;
        }
    }
}
