package com.mysteryinvestigator.repository;

import com.mysteryinvestigator.model.CaseFile;
import com.mysteryinvestigator.model.Clue;
import com.mysteryinvestigator.model.ClueImportance;
import com.mysteryinvestigator.model.CrimeType;
import com.mysteryinvestigator.model.Difficulty;
import com.mysteryinvestigator.model.Location;
import com.mysteryinvestigator.model.Suspect;
import com.mysteryinvestigator.model.TimelineEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Local repository for fixed seed data used to build playable mystery cases.
 */
public class SeedDataRepository {

    public String getCaseTitle() {
        return "The Midnight Gallery Theft";
    }

    public String getVictim() {
        return "Helena Price (Museum Curator)";
    }

    public CrimeType getCrimeType() {
        return CrimeType.THEFT;
    }

    public String getCrimeLocation() {
        return "Ravenwood Private Gallery";
    }

    public String getTrueCulpritId() {
        return "S3";
    }

    public List<Suspect> buildSuspects(Difficulty difficulty) {
        List<Suspect> suspects = new ArrayList<>();
        suspects.add(new Suspect(
                "S1",
                "Adrian Vale",
                "Artist",
                "Former collaborator",
                "Helena canceled his headline exhibition after a public dispute.",
                "I was on the roof patio taking a call from my agent.",
                "Impulsive and proud",
                "He forged one of his own paintings years ago.",
                "Helena and I fought, but I did not steal anything.",
                "Avoids direct eye contact whenever finances are discussed.",
                "",
                6,
                5,
                false
        ));
        suspects.add(new Suspect(
                "S2",
                "Nora Finch",
                "Security Guard",
                "Head of night security",
                "She feared losing her job after repeated system failures.",
                "I followed my normal patrol route near the east wing.",
                "Disciplined and guarded",
                "She disabled cameras once before to hide a smoking break.",
                "The alarm glitch was technical, not criminal.",
                "Answers quickly, then over-explains procedures.",
                "",
                5,
                7,
                false
        ));
        suspects.add(new Suspect(
                "S3",
                "Victor Hale",
                "Private Collector",
                "Major donor and board advisor",
                "He desperately needed a rare artifact to secure a debt deal.",
                "I left for a charity dinner at 9:30 PM.",
                "Polished and manipulative",
                "He is heavily in debt and secretly bidding on stolen items.",
                "This accusation is absurd. My reputation is spotless.",
                "Smiles before answering and stalls with legal threats.",
                "I was at dinner by 9:30 PM. Ask the valet.",
                9,
                9,
                true
        ));
        suspects.add(new Suspect(
                "S4",
                "Elise Rowan",
                "Curator Assistant",
                "Victim's direct report",
                "Helena blocked her promotion and controlled all credit.",
                "I was cataloging old invoices in the back office.",
                "Nervous but sincere",
                "She planned to resign and already interviewed elsewhere.",
                "I heard a crate move, then saw shadows in storage.",
                "Fidgets when asked about promotion frustrations.",
                "",
                6,
                6,
                false
        ));

        if (difficulty == Difficulty.HARD) {
            suspects.add(new Suspect(
                    "S5",
                    "Milo Quill",
                    "Journalist",
                    "Frequent event guest",
                    "He wanted an explosive headline and inside access.",
                    "I was outside by the press van editing notes.",
                    "Charming and opportunistic",
                    "He paid a source for fake insider tips.",
                    "I report mysteries. I do not create them.",
                    "Deflects with jokes when timeline details are requested.",
                    "",
                    4,
                    4,
                    false
            ));
        }

        if (difficulty == Difficulty.EASY) {
            return List.copyOf(suspects.subList(0, 3));
        }
        return List.copyOf(suspects);
    }

    public List<Clue> buildClues(Difficulty difficulty) {
        if (difficulty == Difficulty.EASY) {
            return List.of(
                    new Clue(
                            "C1",
                            "Torn Leather Glove",
                            "A glove fragment with luxury stitching and trace lacquer.",
                            "Crime Scene",
                            "S3",
                            ClueImportance.HIGH,
                            false,
                            null
                    ),
                    new Clue(
                            "C2",
                            "Camera Maintenance Log",
                            "A signed maintenance override report from security.",
                            "Gallery Storage Room",
                            "S2",
                            ClueImportance.MEDIUM,
                            false,
                            null
                    ),
                    new Clue(
                            "C3",
                            "Hidden Auction Receipt",
                            "A receipt for a discreet pre-sale linked to Victor's shell company.",
                            "Victim's Office",
                            "S3",
                            ClueImportance.CRITICAL,
                            false,
                            null
                    ),
                    new Clue(
                            "C6",
                            "Security Badge Fragment",
                            "A snapped visitor badge with Victor's initials scratched inside.",
                            "Crime Scene",
                            "S3",
                            ClueImportance.HIGH,
                            false,
                            null
                    ),
                    new Clue(
                            "C7",
                            "Threatening Note",
                            "An unsigned note demanding Helena cancel a private acquisition.",
                            "Victim's Office",
                            "S1",
                            ClueImportance.MEDIUM,
                            false,
                            null
                    ),
                    new Clue(
                            "C8",
                            "Valet Parking Ticket",
                            "A ticket timestamped 10:35 PM, contradicting an early departure claim.",
                            "Gallery Storage Room",
                            "S3",
                            ClueImportance.CRITICAL,
                            false,
                            null
                    )
            );
        }

        List<Clue> clues = new ArrayList<>(List.of(
                new Clue(
                        "C1",
                        "Torn Leather Glove",
                        "A glove fragment with luxury stitching and trace lacquer.",
                        "Crime Scene",
                        "S3",
                        ClueImportance.HIGH,
                        false,
                        null
                ),
                new Clue(
                        "C2",
                        "Deactivated Camera Log",
                        "A camera feed was disabled at 10:03 PM using a master keycard.",
                        "Gallery Storage Room",
                        "S2",
                        ClueImportance.MEDIUM,
                        true,
                        null
                ),
                new Clue(
                        "C3",
                        "Hidden Auction Receipt",
                        "A receipt for a discreet pre-sale linked to Victor's shell company.",
                        "Victim's Office",
                        "S3",
                        ClueImportance.CRITICAL,
                        false,
                        "interview:S4"
                ),
                new Clue(
                        "C4",
                        "Muddy Footprint",
                        "A partial print with paint dust found near a side entrance.",
                        "Gallery Storage Room",
                        "S1",
                        ClueImportance.LOW,
                        true,
                        null
                ),
                new Clue(
                        "C5",
                        "Broken Pocket Watch",
                        "A cracked watch stopped at 10:11 PM with Elise's initials engraved.",
                        "Gallery Storage Room",
                        "S4",
                        ClueImportance.MEDIUM,
                        true,
                        null
                ),
                new Clue(
                        "C6",
                        "Security Badge Fragment",
                        "A snapped visitor badge with Victor's initials scratched inside.",
                        "Crime Scene",
                        "S3",
                        ClueImportance.HIGH,
                        false,
                        null
                ),
                new Clue(
                        "C7",
                        "Threatening Note",
                        "An unsigned note demanding Helena cancel a private acquisition.",
                        "Victim's Office",
                        "S1",
                        ClueImportance.MEDIUM,
                        false,
                        null
                ),
                new Clue(
                        "C8",
                        "Valet Parking Ticket",
                        "A ticket timestamped 10:35 PM, contradicting an early departure claim.",
                        "Gallery Storage Room",
                        "S3",
                        ClueImportance.CRITICAL,
                        false,
                        "clue:C6"
                )
        ));

        if (difficulty == Difficulty.HARD) {
            clues.add(new Clue(
                    "C9",
                    "Anonymous Voice Recorder",
                    "A recorder with a disguised voice offering payment for blackout access.",
                    "Rear Alleyway",
                    "S5",
                    ClueImportance.MEDIUM,
                    true,
                    null
            ));
            clues.add(new Clue(
                    "C10",
                    "Solvent-Stained Cloth",
                    "A cleaning cloth with solvent matching the stolen display case.",
                    "Rear Alleyway",
                    "S3",
                    ClueImportance.HIGH,
                    false,
                    "interview:S2"
            ));
        }
        return List.copyOf(clues);
    }

    public List<Location> buildLocations(Difficulty difficulty) {
        List<Location> locations = new ArrayList<>(List.of(
                new Location(
                        "Crime Scene",
                        "Main exhibition hall where the display case was breached.",
                        List.of("C1", "C6")
                ),
                new Location(
                        "Victim's Office",
                        "A private office overlooking the gallery floor.",
                        List.of("C3", "C7")
                ),
                new Location(
                        "Gallery Storage Room",
                        "A cramped room of crates, tools, and archived display parts.",
                        List.of("C2", "C4", "C5", "C8")
                )
        ));

        if (difficulty == Difficulty.HARD) {
            locations.add(new Location(
                    "Rear Alleyway",
                    "A narrow service lane behind the loading dock.",
                    List.of("C9", "C10")
            ));
        }
        return List.copyOf(locations);
    }

    public List<TimelineEvent> buildTimeline(Difficulty difficulty) {
        List<TimelineEvent> timeline = new ArrayList<>(List.of(
                new TimelineEvent("20:40", "Gallery closes to guests. Security begins final walkthrough.", "S2"),
                new TimelineEvent("21:05", "Adrian and Helena are overheard arguing near the west exhibit.", "S1"),
                new TimelineEvent("21:30", "Victor claims he departed for a charity dinner.", "S3"),
                new TimelineEvent("21:48", "A short power flicker affects the storage wing cameras.", null),
                new TimelineEvent("22:03", "Alarm monitoring logs a four-minute blind spot.", "S2"),
                new TimelineEvent("22:10", "Elise reports hearing a crate dragged across concrete.", "S4"),
                new TimelineEvent("22:35", "Valet ticket confirms Victor's car leaves much later than stated.", "S3")
        ));

        if (difficulty == Difficulty.HARD) {
            timeline.add(new TimelineEvent("22:22", "A press van exits the alleyway without checking out.", "S5"));
        }
        return List.copyOf(timeline);
    }

    public CaseFile asTemplateCase(Difficulty difficulty) {
        List<Suspect> suspects = buildSuspects(difficulty);
        List<Clue> clues = buildClues(difficulty);
        List<Location> locations = buildLocations(difficulty);
        List<TimelineEvent> timeline = buildTimeline(difficulty);
        List<String> redHerrings = clues.stream().filter(Clue::isRedHerring).map(Clue::getId).toList();

        return new CaseFile(
                getCaseTitle(),
                getVictim(),
                getCrimeType(),
                getCrimeLocation(),
                suspects,
                clues,
                locations,
                timeline,
                getTrueCulpritId(),
                redHerrings
        );
    }
}
