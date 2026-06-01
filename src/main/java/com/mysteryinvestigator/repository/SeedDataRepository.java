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
    public static final String TEMPLATE_GALLERY_THEFT = "gallery_theft";
    public static final String TEMPLATE_MANOR_POISONING = "manor_poisoning";
    public static final String TEMPLATE_HARBOR_SABOTAGE = "harbor_sabotage";

        private static final String LOCATION_CRIME_SCENE = "Crime Scene";
        private static final String LOCATION_GALLERY_STORAGE_ROOM = "Gallery Storage Room";
        private static final String LOCATION_VICTIMS_OFFICE = "Victim's Office";
        private static final String LOCATION_REAR_ALLEYWAY = "Rear Alleyway";
        private static final String LOCATION_DINING_HALL = "Dining Hall";
        private static final String LOCATION_STUDY = "Study";
        private static final String LOCATION_SERVANTS_QUARTERS = "Servants' Quarters";
        private static final String LOCATION_CONTROL_TOWER = "Control Tower";
        private static final String LOCATION_BROKER_OFFICE = "Broker Office";
        private static final String LOCATION_FUEL_DEPOT = "Fuel Depot";
        private static final String LOCATION_DRY_DOCK = "Dry Dock";
        private static final String UNLOCK_INTERVIEW_S4 = "interview:S4";

    public List<String> getTemplateIds() {
        return List.of(
                TEMPLATE_GALLERY_THEFT,
                TEMPLATE_MANOR_POISONING,
                TEMPLATE_HARBOR_SABOTAGE
        );
    }

    public CaseFile buildCaseTemplate(String templateId, Difficulty difficulty) {
        return switch (templateId) {
            case TEMPLATE_GALLERY_THEFT -> asTemplateCase(difficulty);
            case TEMPLATE_MANOR_POISONING -> buildManorPoisoningCase(difficulty);
            case TEMPLATE_HARBOR_SABOTAGE -> buildHarborSabotageCase(difficulty);
            default -> throw new IllegalArgumentException("Unknown case template: " + templateId);
        };
    }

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
                            LOCATION_CRIME_SCENE,
                            "S3",
                            ClueImportance.HIGH,
                            false,
                            null
                    ),
                    new Clue(
                            "C2",
                            "Camera Maintenance Log",
                            "A signed maintenance override report from security.",
                            LOCATION_GALLERY_STORAGE_ROOM,
                            "S2",
                            ClueImportance.MEDIUM,
                            false,
                            null
                    ),
                    new Clue(
                            "C3",
                            "Hidden Auction Receipt",
                            "A receipt for a discreet pre-sale linked to Victor's shell company.",
                            LOCATION_VICTIMS_OFFICE,
                            "S3",
                            ClueImportance.CRITICAL,
                            false,
                            null
                    ),
                    new Clue(
                            "C6",
                            "Security Badge Fragment",
                            "A snapped visitor badge with Victor's initials scratched inside.",
                            LOCATION_CRIME_SCENE,
                            "S3",
                            ClueImportance.HIGH,
                            false,
                            null
                    ),
                    new Clue(
                            "C7",
                            "Threatening Note",
                            "An unsigned note demanding Helena cancel a private acquisition.",
                            LOCATION_VICTIMS_OFFICE,
                            "S1",
                            ClueImportance.MEDIUM,
                            false,
                            null
                    ),
                    new Clue(
                            "C8",
                            "Valet Parking Ticket",
                            "A ticket timestamped 10:35 PM, contradicting an early departure claim.",
                            LOCATION_GALLERY_STORAGE_ROOM,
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
                        LOCATION_CRIME_SCENE,
                        "S3",
                        ClueImportance.HIGH,
                        false,
                        null
                ),
                new Clue(
                        "C2",
                        "Deactivated Camera Log",
                        "A camera feed was disabled at 10:03 PM using a master keycard.",
                        LOCATION_GALLERY_STORAGE_ROOM,
                        "S2",
                        ClueImportance.MEDIUM,
                        true,
                        null
                ),
                new Clue(
                        "C3",
                        "Hidden Auction Receipt",
                        "A receipt for a discreet pre-sale linked to Victor's shell company.",
                        LOCATION_VICTIMS_OFFICE,
                        "S3",
                        ClueImportance.CRITICAL,
                        false,
                        UNLOCK_INTERVIEW_S4
                ),
                new Clue(
                        "C4",
                        "Muddy Footprint",
                        "A partial print with paint dust found near a side entrance.",
                        LOCATION_GALLERY_STORAGE_ROOM,
                        "S1",
                        ClueImportance.LOW,
                        true,
                        null
                ),
                new Clue(
                        "C5",
                        "Broken Pocket Watch",
                        "A cracked watch stopped at 10:11 PM with Elise's initials engraved.",
                        LOCATION_GALLERY_STORAGE_ROOM,
                        "S4",
                        ClueImportance.MEDIUM,
                        true,
                        null
                ),
                new Clue(
                        "C6",
                        "Security Badge Fragment",
                        "A snapped visitor badge with Victor's initials scratched inside.",
                        LOCATION_CRIME_SCENE,
                        "S3",
                        ClueImportance.HIGH,
                        false,
                        null
                ),
                new Clue(
                        "C7",
                        "Threatening Note",
                        "An unsigned note demanding Helena cancel a private acquisition.",
                        LOCATION_VICTIMS_OFFICE,
                        "S1",
                        ClueImportance.MEDIUM,
                        false,
                        null
                ),
                new Clue(
                        "C8",
                        "Valet Parking Ticket",
                        "A ticket timestamped 10:35 PM, contradicting an early departure claim.",
                        LOCATION_GALLERY_STORAGE_ROOM,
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
                    LOCATION_REAR_ALLEYWAY,
                    "S5",
                    ClueImportance.MEDIUM,
                    true,
                    null
            ));
            clues.add(new Clue(
                    "C10",
                    "Solvent-Stained Cloth",
                    "A cleaning cloth with solvent matching the stolen display case.",
                    LOCATION_REAR_ALLEYWAY,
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
                        LOCATION_CRIME_SCENE,
                        "Main exhibition hall where the display case was breached.",
                        List.of("C1", "C6")
                ),
                new Location(
                        LOCATION_VICTIMS_OFFICE,
                        "A private office overlooking the gallery floor.",
                        List.of("C3", "C7")
                ),
                new Location(
                        LOCATION_GALLERY_STORAGE_ROOM,
                        "A cramped room of crates, tools, and archived display parts.",
                        List.of("C2", "C4", "C5", "C8")
                )
        ));

        if (difficulty == Difficulty.HARD) {
            locations.add(new Location(
                    LOCATION_REAR_ALLEYWAY,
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

                return new CaseFile(new CaseFile.CaseData(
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
                ));
    }

    private CaseFile buildManorPoisoningCase(Difficulty difficulty) {
        List<Suspect> suspects = new ArrayList<>(List.of(
                new Suspect(
                        "S1",
                        "Celia Ashford",
                        "Estate Heir",
                        "Niece and sole beneficiary",
                        "Her inheritance was frozen unless she proved she could run the estate.",
                        "I was greeting guests in the foyer after dinner.",
                        "Composed and calculating",
                        "She secretly negotiated to sell a family painting.",
                        "Uncle was strict, but I had nothing to gain by killing him tonight.",
                        "Answers politely while avoiding financial specifics.",
                        "",
                        7,
                        6,
                        false
                ),
                new Suspect(
                        "S2",
                        "Dr. Rowan Pike",
                        "Family Physician",
                        "Victim's private doctor",
                        "The victim planned to replace him after a malpractice complaint.",
                        "I was in the study preparing his evening medication.",
                        "Clinical and detached",
                        "He altered dosage records to hide past mistakes.",
                        "The dose was routine. Someone else interfered.",
                        "Clenches jaw when asked about records.",
                        "",
                        6,
                        7,
                        false
                ),
                new Suspect(
                        "S3",
                        "Felix Dorne",
                        "Head Butler",
                        "Managed nightly service",
                        "He was being blackmailed over debt and theft allegations.",
                        "I stayed in the pantry inventory room after cleanup.",
                        "Precise and guarded",
                        "He had hidden gambling debts tied to loan sharks.",
                        "I served the decanter and left. That is all.",
                        "Rehearsed responses and watches every reaction.",
                        "I never re-entered the dining hall after 9:00 PM.",
                        9,
                        9,
                        true
                ),
                new Suspect(
                        "S4",
                        "Iris Vale",
                        "Chef",
                        "Prepared dinner service",
                        "The victim blamed her for prior banquet failures.",
                        "I was in the kitchen balancing inventory and cleanup.",
                        "Fiery and direct",
                        "She pawned silverware to pay overdue rent.",
                        "I argued with him earlier, but I never touched his drink.",
                        "Speaks loudly, then softens when timelines are questioned.",
                        "",
                        5,
                        5,
                        false
                )
        ));

        if (difficulty == Difficulty.HARD) {
            suspects.add(new Suspect(
                    "S5",
                    "Gideon Cross",
                    "Accountant",
                    "Estate financial adviser",
                    "He hid severe losses in estate accounts.",
                    "I was updating ledgers in the annex office.",
                    "Nervous and meticulous",
                    "He forged approval signatures for months.",
                    "I work with numbers, not poison.",
                    "Constantly checks his watch when questioned.",
                    "",
                    5,
                    4,
                    false
            ));
        }

        if (difficulty == Difficulty.EASY) {
            suspects = new ArrayList<>(suspects.subList(0, 3));
        }

        List<Clue> clues;
        if (difficulty == Difficulty.EASY) {
            clues = new ArrayList<>(List.of(
                                        new Clue("C1", "Poisoned Decanter", "Traces of bitter extract line the crystal decanter.", LOCATION_DINING_HALL, "S3", ClueImportance.HIGH, false, null),
                                        new Clue("C2", "Medical Ledger", "Dosage timings were altered after evening rounds.", LOCATION_STUDY, "S2", ClueImportance.MEDIUM, false, null),
                                        new Clue("C3", "Butler Passkey", "A master passkey was used to access the locked cabinet.", LOCATION_SERVANTS_QUARTERS, "S3", ClueImportance.HIGH, false, null),
                                        new Clue("C4", "Inheritance Contract", "A marked contract reveals urgent payout pressure.", LOCATION_STUDY, "S1", ClueImportance.MEDIUM, false, null),
                                        new Clue("C5", "Burned Betting Slips", "Half-burned slips tie Felix to a high-interest lender.", LOCATION_SERVANTS_QUARTERS, "S3", ClueImportance.CRITICAL, false, null),
                                        new Clue("C6", "Late-night Call Log", "A deleted call to a debt collector occurred after the poisoning.", LOCATION_STUDY, "S3", ClueImportance.CRITICAL, false, null)
            ));
        } else {
            clues = new ArrayList<>(List.of(
                                        new Clue("C1", "Poisoned Decanter", "Traces of bitter extract line the crystal decanter.", LOCATION_DINING_HALL, "S3", ClueImportance.HIGH, false, null),
                                        new Clue("C2", "Medical Ledger", "Dosage timings were altered after evening rounds.", LOCATION_STUDY, "S2", ClueImportance.MEDIUM, true, null),
                                        new Clue("C3", "Butler Passkey", "A master passkey was used to access the locked cabinet.", LOCATION_SERVANTS_QUARTERS, "S3", ClueImportance.HIGH, false, null),
                    new Clue("C4", "Kitchen Ash Sample", "Charcoal residue suggests a recipe card was destroyed.", "Kitchen", "S4", ClueImportance.LOW, true, null),
                                        new Clue("C5", "Inheritance Contract", "A marked contract reveals urgent payout pressure.", LOCATION_STUDY, "S1", ClueImportance.MEDIUM, false, null),
                                        new Clue("C6", "Burned Betting Slips", "Half-burned slips tie Felix to a high-interest lender.", LOCATION_SERVANTS_QUARTERS, "S3", ClueImportance.CRITICAL, false, "interview:S2"),
                    new Clue("C7", "Garden Footprint", "A mud trail from the garden misleads toward kitchen staff.", "Garden Veranda", "S4", ClueImportance.LOW, true, null),
                                        new Clue("C8", "Late-night Call Log", "A deleted call to a debt collector occurred after the poisoning.", LOCATION_STUDY, "S3", ClueImportance.CRITICAL, false, "clue:C3")
            ));

            if (difficulty == Difficulty.HARD) {
                clues.add(new Clue("C9", "Spare Gloves", "Accounting-room gloves carry no toxin despite rumor.", "Annex Office", "S5", ClueImportance.MEDIUM, true, null));
                                clues.add(new Clue("C10", "Vial Cap Fragment", "A cap fragment matches the poison carrier hidden in linen bins.", LOCATION_SERVANTS_QUARTERS, "S3", ClueImportance.HIGH, false, UNLOCK_INTERVIEW_S4));
            }
        }

        List<Location> locations = new ArrayList<>(List.of(
                                new Location(LOCATION_DINING_HALL, "Lavish room where dinner and toasts concluded.", List.of("C1")),
                                new Location(LOCATION_STUDY, "Private office with legal papers and medicine logs.", List.of("C2", "C5", "C8")),
                                new Location(LOCATION_SERVANTS_QUARTERS, "Narrow back corridor and inventory cupboards.", List.of("C3", "C6"))
        ));
        if (difficulty != Difficulty.EASY) {
            locations.add(new Location("Kitchen", "Workstation with ovens, spice racks, and ash bins.", List.of("C4", "C7")));
        }
        if (difficulty == Difficulty.HARD) {
            locations.add(new Location("Annex Office", "Small accounting room overlooking the courtyard.", List.of("C9", "C10")));
        }

        List<TimelineEvent> timeline = new ArrayList<>(List.of(
                new TimelineEvent("20:15", "Dinner service begins for estate residents and guests.", "S4"),
                new TimelineEvent("20:42", "Victim requests private decanter service in the dining hall.", "S3"),
                new TimelineEvent("21:05", "Medication check documented in the study ledger.", "S2"),
                new TimelineEvent("21:26", "A heated argument over inheritance is overheard.", "S1"),
                new TimelineEvent("21:40", "Victim collapses shortly after final toast.", null),
                new TimelineEvent("21:52", "Butler reports pantry inventory discrepancy.", "S3"),
                new TimelineEvent("22:08", "Phone logs show an unreported outgoing call.", "S3")
        ));
        if (difficulty == Difficulty.HARD) {
            timeline.add(new TimelineEvent("22:16", "Annex office window is found open despite storm conditions.", "S5"));
        }

        return createCaseFile(new CaseTemplateData(
                "The Crimson Manor Poisoning",
                "Lord Bennett Ashford",
                CrimeType.MURDER,
                "Ashford Manor",
                suspects,
                clues,
                locations,
                timeline,
                "S3"
        ));
    }

    private CaseFile buildHarborSabotageCase(Difficulty difficulty) {
        List<Suspect> suspects = new ArrayList<>(List.of(
                new Suspect(
                        "S1",
                        "Lena Ortiz",
                        "Chief Engineer",
                        "Maintained dock power grid",
                        "She was blamed for recurring equipment failures.",
                        "I was calibrating backup relays near dry dock three.",
                        "Focused and blunt",
                        "She bypassed safety audits to keep schedules on track.",
                        "My systems were stable until someone rewired the relay trunk.",
                        "Becomes defensive when timeline gaps are highlighted.",
                        "",
                        6,
                        8,
                        false
                ),
                new Suspect(
                        "S2",
                        "Roman Kade",
                        "Shipping Broker",
                        "Negotiated cargo allocations",
                        "A delayed shipment would trigger profitable insurance clauses.",
                        "I left before the outage to meet investors downtown.",
                        "Smooth and evasive",
                        "He owns a hidden stake in a competing shipping route.",
                        "I had no reason to touch harbor infrastructure.",
                        "Deflects with legal language and vague travel details.",
                        "I was nowhere near the control tower after 8:30 PM.",
                        9,
                        9,
                        true
                ),
                new Suspect(
                        "S3",
                        "Tomi Briggs",
                        "Dock Foreman",
                        "Oversaw loading crews",
                        "He was furious about outsourced labor replacing his team.",
                        "I was supervising crate scans by the fuel depot.",
                        "Loyal and hot-tempered",
                        "He sold internal schedules for side cash.",
                        "I yelled, sure, but I never cut power.",
                        "Shifts blame to management whenever pressed.",
                        "",
                        6,
                        6,
                        false
                ),
                new Suspect(
                        "S4",
                        "Priya Nadir",
                        "Logistics Analyst",
                        "Tracked vessel routing",
                        "Her promotion depended on proving a major process overhaul.",
                        "I was in the tower reconciling route deviations.",
                        "Quiet and analytical",
                        "She manipulated performance metrics in a prior quarter.",
                        "I documented the anomaly before the blackout spread.",
                        "Pauses before answering anything about route overrides.",
                        "",
                        5,
                        5,
                        false
                )
        ));

        if (difficulty == Difficulty.HARD) {
            suspects.add(new Suspect(
                    "S5",
                    "Nico Reef",
                    "Independent Captain",
                    "Frequent off-manifest contractor",
                    "He stood to gain from rerouted cargo inspections.",
                    "My vessel never crossed inner harbor that night.",
                    "Charismatic and reckless",
                    "He smuggled high-value components through side docks.",
                    "Everyone blames the outsider first.",
                    "Laughs during serious questioning.",
                    "",
                    5,
                    4,
                    false
            ));
        }

        if (difficulty == Difficulty.EASY) {
            suspects = new ArrayList<>(suspects.subList(0, 3));
        }

        List<Clue> clues;
        if (difficulty == Difficulty.EASY) {
            clues = new ArrayList<>(List.of(
                                        new Clue("C1", "Relay Jumper Wire", "A custom jumper bypassed safety cutoffs in the control panel.", LOCATION_CONTROL_TOWER, "S2", ClueImportance.HIGH, false, null),
                                        new Clue("C2", "Insurance Addendum", "A hidden clause profits from delay penalties after outages.", LOCATION_BROKER_OFFICE, "S2", ClueImportance.CRITICAL, false, null),
                                        new Clue("C3", "Fuel Depot Access Log", "A late badge swipe appears under borrowed credentials.", LOCATION_FUEL_DEPOT, "S3", ClueImportance.MEDIUM, false, null),
                                        new Clue("C4", "Route Override Memo", "A memo points to unauthorized routing experiments.", LOCATION_CONTROL_TOWER, "S4", ClueImportance.MEDIUM, false, null),
                                        new Clue("C5", "Valet Marina Ticket", "A marina ticket time conflicts with Roman's investor alibi.", LOCATION_DRY_DOCK, "S2", ClueImportance.CRITICAL, false, null),
                                        new Clue("C6", "Signal Interference Tool", "A handheld scrambler is hidden behind broker manifests.", LOCATION_BROKER_OFFICE, "S2", ClueImportance.HIGH, false, null)
            ));
        } else {
            clues = new ArrayList<>(List.of(
                                        new Clue("C1", "Relay Jumper Wire", "A custom jumper bypassed safety cutoffs in the control panel.", LOCATION_CONTROL_TOWER, "S2", ClueImportance.HIGH, false, null),
                                        new Clue("C2", "Insurance Addendum", "A hidden clause profits from delay penalties after outages.", LOCATION_BROKER_OFFICE, "S2", ClueImportance.CRITICAL, false, UNLOCK_INTERVIEW_S4),
                                        new Clue("C3", "Fuel Depot Access Log", "A late badge swipe appears under borrowed credentials.", LOCATION_FUEL_DEPOT, "S3", ClueImportance.MEDIUM, true, null),
                                        new Clue("C4", "Route Override Memo", "A memo points to unauthorized routing experiments.", LOCATION_CONTROL_TOWER, "S4", ClueImportance.MEDIUM, true, null),
                                        new Clue("C5", "Damaged Hard Hat", "An engineer's hard hat is found near a sealed conduit.", LOCATION_DRY_DOCK, "S1", ClueImportance.LOW, true, null),
                                        new Clue("C6", "Valet Marina Ticket", "A marina ticket time conflicts with Roman's investor alibi.", LOCATION_DRY_DOCK, "S2", ClueImportance.CRITICAL, false, "clue:C1"),
                                        new Clue("C7", "Signal Interference Tool", "A handheld scrambler is hidden behind broker manifests.", LOCATION_BROKER_OFFICE, "S2", ClueImportance.HIGH, false, null),
                                        new Clue("C8", "Threat Message Printout", "A warning message pressures the harbor master to delay inspections.", LOCATION_CONTROL_TOWER, "S2", ClueImportance.HIGH, false, null)
            ));

            if (difficulty == Difficulty.HARD) {
                clues.add(new Clue("C9", "Smuggler Dock Stamp", "An unofficial dock stamp links to off-manifest unloading.", "Container Yard", "S5", ClueImportance.MEDIUM, true, null));
                                clues.add(new Clue("C10", "Conduit Solvent Residue", "Residue matches the solvent used on sabotaged relay housings.", LOCATION_DRY_DOCK, "S2", ClueImportance.HIGH, false, "interview:S1"));
            }
        }

        List<Location> locations = new ArrayList<>(List.of(
                                new Location(LOCATION_CONTROL_TOWER, "Operations center with route displays and relay controls.", List.of("C1", "C4", "C8")),
                                new Location(LOCATION_DRY_DOCK, "Maintenance lanes beside inactive vessels.", List.of("C5", "C6")),
                                new Location(LOCATION_BROKER_OFFICE, "Private office packed with contracts and manifests.", List.of("C2", "C7"))
        ));
        if (difficulty != Difficulty.EASY) {
                        locations.add(new Location(LOCATION_FUEL_DEPOT, "Restricted zone with badge-secured entry.", List.of("C3")));
        }
        if (difficulty == Difficulty.HARD) {
            locations.add(new Location("Container Yard", "Stacked cargo corridor with blind corners.", List.of("C9", "C10")));
        }

        List<TimelineEvent> timeline = new ArrayList<>(List.of(
                new TimelineEvent("19:50", "Evening cargo sequencing starts under tight weather constraints.", "S4"),
                new TimelineEvent("20:12", "Control tower logs a brief unauthorized relay command.", "S2"),
                new TimelineEvent("20:27", "Dock foreman reports delayed fuel transfer authorization.", "S3"),
                new TimelineEvent("20:41", "Power instability begins near dry dock sectors.", "S1"),
                new TimelineEvent("20:53", "Harbor-wide outage stalls departures.", null),
                new TimelineEvent("21:10", "Broker claims he already left for an investor meeting.", "S2"),
                new TimelineEvent("21:24", "Marina ticket records broker vehicle still on site.", "S2")
        ));
        if (difficulty == Difficulty.HARD) {
            timeline.add(new TimelineEvent("21:16", "Unregistered vessel pings the outer channel briefly.", "S5"));
        }

        return createCaseFile(new CaseTemplateData(
                "Sabotage at Blackwater Harbor",
                "Marta Voss (Harbor Master)",
                CrimeType.SABOTAGE,
                "Blackwater Harbor Authority",
                suspects,
                clues,
                locations,
                timeline,
                "S2"
        ));
    }

    private CaseFile createCaseFile(CaseTemplateData templateData) {
                List<String> redHerrings = templateData.clues().stream().filter(Clue::isRedHerring).map(Clue::getId).toList();
        return new CaseFile(new CaseFile.CaseData(
                templateData.title(),
                templateData.victim(),
                templateData.crimeType(),
                templateData.crimeLocation(),
                templateData.suspects(),
                templateData.clues(),
                templateData.locations(),
                templateData.timeline(),
                templateData.trueCulpritId(),
                redHerrings
        ));
    }

    private record CaseTemplateData(
            String title,
            String victim,
            CrimeType crimeType,
            String crimeLocation,
            List<Suspect> suspects,
            List<Clue> clues,
            List<Location> locations,
            List<TimelineEvent> timeline,
            String trueCulpritId
    ) {
    }
}
