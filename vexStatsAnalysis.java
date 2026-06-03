import java.util.*;

public class vexStatsAnalysis {

    public static class Match { // match class

        private Team[] teamList = new Team[4];
        private int[] score = new int[2];
        private boolean redAwp;
        private boolean blueAwp;

        public Match(Team red1, Team red2, Team blue1, Team blue2, int redScore, int blueScore, boolean rAwp, boolean bAwp) { // constructor
            teamList[0] = red1;
            teamList[1] = red2;
            teamList[2] = blue1;
            teamList[3] = blue2;
            score[0] = redScore;
            score[1] = blueScore;
            redAwp = rAwp;
            blueAwp = bAwp;
        }

        public Team[] getTeamList() { // getters
            return teamList;
        }

        public int[] getScore() {
            return score;
        }

        public boolean getRedAwp() {
            return redAwp;
        }

        public boolean getBlueAwp() {
            return blueAwp;
        }
    }

    public static class Competition { 

        private String competitionName;
        private ArrayList<Match> matchlist;

        public Competition(String name) {
            competitionName = name;
            matchlist = new ArrayList<>(); // arraylist of matches
        }

        public String getCompetitionName() {
            return competitionName;
        }

        public ArrayList<Match> getMatchList() {
            return matchlist;
        }
        
        public int getWP(String teamNum) {
            int wp = 0;
            for (Match m : matchlist) { // goes through the matches and checks for wp
                Team[] tList = m.getTeamList();
                boolean isRed = (tList[0].getTeamNumber().equals(teamNum) || tList[1].getTeamNumber().equals(teamNum));
                boolean isBlue = (tList[2].getTeamNumber().equals(teamNum) || tList[3].getTeamNumber().equals(teamNum));

                if (isRed || isBlue) {
                    int[] scores = m.getScore();
                    int allianceScore = isRed ? scores[0] : scores[1];
                    int oppScore = isRed ? scores[1] : scores[0];

                    if (allianceScore > oppScore) {
                        wp += 2;
                    } else if (allianceScore == oppScore) {
                        wp += 1;
                    }

                    if ((isRed && m.getRedAwp()) || (!isRed && m.getBlueAwp())) {
                        wp += 1;
                    }
                }
            }
            return wp;
        }

        public void getRankings() {
            System.out.println("\nRankings for " + competitionName + ":");
            ArrayList<String> teamsPresent = new ArrayList<>();
            for (Match match : matchlist) {
                for (Team t : match.getTeamList()) {
                    if (t != null && !teamsPresent.contains(t.getTeamNumber())) {
                        teamsPresent.add(t.getTeamNumber());
                    }
                }
            }

            if (teamsPresent.isEmpty()) {
                System.out.println("No matches recorded yet.");
                return;
            }

            int numTeams = teamsPresent.size();
            int[] teamWPs = new int[numTeams];
            for (int i = 0; i < numTeams; i++) { // simple selection sort to sort teams by winpoint, accounting for awp
                teamWPs[i] = getWP(teamsPresent.get(i));
            }

            for (int i = 0; i < numTeams - 1; i++) {
                int maxIndex = i;
                
                for (int j = i + 1; j < numTeams; j++) {
                    if (teamWPs[j] > teamWPs[maxIndex]) {
                        maxIndex = j; 
                    }
                }
                
                int tempWp = teamWPs[maxIndex];
                teamWPs[maxIndex] = teamWPs[i];
                teamWPs[i] = tempWp;

                String tempTeam = teamsPresent.get(maxIndex);
                teamsPresent.set(maxIndex, teamsPresent.get(i));
                teamsPresent.set(i, tempTeam);
            }

            int rank = 1;
            for (int i = 0; i < numTeams; i++) { // calculates stats for each team then prints out in a nice table ahh format
                String tNum = teamsPresent.get(i);
                int finalWp = teamWPs[i];

                int wins = 0, losses = 0, ties = 0, awpCount = 0, played = 0;

                for (Match m : matchlist) {
                    Team[] tList = m.getTeamList();
                    boolean isRed = (tList[0].getTeamNumber().equals(tNum) || tList[1].getTeamNumber().equals(tNum));
                    boolean isBlue = (tList[2].getTeamNumber().equals(tNum) || tList[3].getTeamNumber().equals(tNum));

                    if (isRed || isBlue) {
                        played++;
                        int[] scores = m.getScore();
                        int allianceScore = isRed ? scores[0] : scores[1];
                        int oppScore = isRed ? scores[1] : scores[0];

                        if (allianceScore > oppScore) {
                            wins++;
                        } else if (allianceScore < oppScore) {
                            losses++;
                        } else {
                            ties++;
                        }

                        if ((isRed && m.getRedAwp()) || (!isRed && m.getBlueAwp())) {
                            awpCount++;
                        }
                    }
                }

                double winRate = (played == 0) ? 0.0 : ((double) wins / played) * 100;
                double awpRate = (played == 0) ? 0.0 : ((double) awpCount / played) * 100;

                String record = wins + "-" + losses + "-" + ties;

                System.out.printf("%2d: %-6s | %-8s | %2d WP | %5.1f%% Win Rate | %5.1f%% AWP Rate\n", rank, tNum, record, finalWp, winRate, awpRate);
                rank++;
            }
        }

        private double calculateCompWinRate(String teamNum) { // self explanatory, calculates win rate based on wins and matches played
            int wins = 0;
            int played = 0;

            for (Match match : matchlist) {
                Team[] teams = match.getTeamList();

                boolean isRed = (teams[0].getTeamNumber().equals(teamNum) || teams[1].getTeamNumber().equals(teamNum));
                boolean isBlue = (teams[2].getTeamNumber().equals(teamNum) || teams[3].getTeamNumber().equals(teamNum));

                if (isRed || isBlue) {
                    played++;
                    int[] scores = match.getScore();
                    int allianceScore = isRed ? scores[0] : scores[1];
                    int oppScore = isRed ? scores[1] : scores[0];

                    if (allianceScore > oppScore) {
                        wins++;
                    }
                }
            }

            if (played == 0) {
                return 0.0;
            }
            return (double) wins / played;
        }

        public void predictOutcome(Team red1, Team red2, Team blue1, Team blue2) { // predicts winner based on win rate of the teams
            double r1WinRate = calculateCompWinRate(red1.getTeamNumber());
            double r2WinRate = calculateCompWinRate(red2.getTeamNumber());
            double b1WinRate = calculateCompWinRate(blue1.getTeamNumber());
            double b2WinRate = calculateCompWinRate(blue2.getTeamNumber());

            double redAvgWinRate = (r1WinRate + r2WinRate) / 2;
            double blueAvgWinRate = (b1WinRate + b2WinRate) / 2;

            System.out.println("\nMatch Prediction for " + red1.getTeamNumber() + " & " + red2.getTeamNumber() + " vs " + blue1.getTeamNumber() + " & " + blue2.getTeamNumber() + ":");
            System.out.printf("Red Alliance Avg Win Rate: %.2f%%\n", redAvgWinRate * 100);
            System.out.printf("Blue Alliance Avg Win Rate: %.2f%%\n", blueAvgWinRate * 100);

            if (redAvgWinRate > blueAvgWinRate) {
                System.out.println("Predicted Winner: Red Alliance");
            } else if (blueAvgWinRate > redAvgWinRate) {
                System.out.println("Predicted Winner: Blue Alliance");
            } else {
                System.out.println("Predicted Outcome: Tie");
            }
        }
    }

    public static class Team { // team class

        private String teamNumber;

        public Team(String num) {
            teamNumber = num;
        }

        public String getTeamNumber() {
            return teamNumber;
        }

        public void getSeasonStats(HashMap<String, Competition> compMap) { // gets sesason stats by filtering out matches with the team then uses the other helper function to calculate and print
            System.out.println("\nSeason stats for team " + teamNumber + ":");
            ArrayList<Match> matchesWithTeam = new ArrayList<>();
            
            for (String compName : compMap.keySet()) {
                Competition comp = compMap.get(compName);

                for (Match match : comp.getMatchList()) {
                    for (Team t : match.getTeamList()) {
                        if (t != null && t.getTeamNumber().equals(teamNumber)) {
                            matchesWithTeam.add(match);
                            break;
                        }
                    }
                }
            }
            printStats(teamNumber, matchesWithTeam);
        }

        public void getStatsAtComp(Competition comp) { // gets stats at a specific comp by filtering out matches with the team then uses the other helper function to calculate and print
            System.out.println("\nStats for team " + teamNumber + " at " + comp.getCompetitionName() + ":");
            ArrayList<Match> matchesWithTeam = new ArrayList<>();
            
            for (Match match : comp.getMatchList()) {
                for (Team t : match.getTeamList()) {
                    if (t != null && t.getTeamNumber().equals(teamNumber)) {
                        matchesWithTeam.add(match);
                        break;
                    }
                }
            }
            printStats(teamNumber, matchesWithTeam);
        }
    }

    public static void printStats(String teamNum, ArrayList<Match> matches) { // stat calculating function
        int wins = 0;
        int losses = 0;
        int ties = 0;
        int awp = 0;
        int wp = 0;

        for (Match match : matches) { // for each match, checks if the team is on red or blue alliance then calculates stats based on score and awp
            Team[] teams = match.getTeamList();
            int[] scores = match.getScore();

            int allianceScore = 0;
            int oppScore = 0;

            boolean isRed = (teams[0].getTeamNumber().equals(teamNum) || teams[1].getTeamNumber().equals(teamNum));

            if (isRed) {
                allianceScore = scores[0];
                oppScore = scores[1];
            } else {
                allianceScore = scores[1];
                oppScore = scores[0];
            }

            if (allianceScore > oppScore) {
                wins++;
                wp += 2;
            } else if (allianceScore < oppScore) {
                losses++;
            } else {
                ties++;
                wp++;
            }

            if (isRed && match.getRedAwp()) {
                awp++;
                wp++;
            } else if (!isRed && match.getBlueAwp()) {
                awp++;
                wp++;
            }
        }
        int matchesPlayed = wins + losses + ties;

        System.out.println("W-L-T: " + wins + "-" + losses + "-" + ties);

        if (matchesPlayed > 0) {
            System.out.println("Win Rate: " + (double) wins / matchesPlayed * 100 + "%");
            System.out.println("AWP Rate: " + (double) awp / matchesPlayed * 100 + "%");
        } else {
            System.out.println("No matches played.");
            System.out.println("AWP Rate: 0.0%");
        }
        System.out.println("WP: " + wp);
    }

    public static void createNewCompetition(Scanner scan, HashMap<String, Competition> compMap) { // creates new competition with scanner
        System.out.println("Enter the name of the competition: ");
        String compName = scan.nextLine();

        if (compMap.containsKey(compName)) {
            System.out.println("Competition already exists!");
        } else {
            Competition comp = new Competition(compName);
            compMap.put(compName, comp);
            System.out.println("Successfully created new competition: " + compName);
        }
    }

    public static void viewTeamStats(Scanner scan, HashMap<String, Team> teamMap, HashMap<String, Competition> compMap) { // views teams stats by asking for info with scanner
        System.out.print("Enter the team number: ");
        String teamNum = scan.nextLine();

        if (teamMap.containsKey(teamNum)) {
            Team team = teamMap.get(teamNum);
            System.out.println("1: View season stats | 2: View stats at a specific competition");
            int statChoice = scan.nextInt();
            scan.nextLine();

            switch (statChoice) {
                case 1:
                    team.getSeasonStats(compMap);
                    break;
                case 2:
                    System.out.print("Enter the name of the competition: ");
                    String compName = scan.nextLine();

                    if (compMap.containsKey(compName)) {
                        Competition comp = compMap.get(compName);
                        team.getStatsAtComp(comp);
                    } else {
                        System.out.println("Competition not found.");
                    }
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } else {
            System.out.println("Team not found.");
        }
    }

    public static void predictMatchOutcome(Scanner scan, HashMap<String, Team> teamMap, HashMap<String, Competition> compMap) { // asks for teams then predicts using helper function
        System.out.print("Enter the name of the competition: ");
        String compName = scan.nextLine();

        if (compMap.containsKey(compName)) {
            Competition comp = compMap.get(compName);

            System.out.print("Enter Red 1: ");
            String r1 = scan.nextLine();
            System.out.print("Enter Red 2: ");
            String r2 = scan.nextLine();
            System.out.print("Enter Blue 1: ");
            String b1 = scan.nextLine();
            System.out.print("Enter Blue 2: ");
            String b2 = scan.nextLine();

            if (teamMap.containsKey(r1) && teamMap.containsKey(r2) && teamMap.containsKey(b1) && teamMap.containsKey(b2)) {
                Team red1 = teamMap.get(r1);
                Team red2 = teamMap.get(r2);
                Team blue1 = teamMap.get(b1);
                Team blue2 = teamMap.get(b2);

                comp.predictOutcome(red1, red2, blue1, blue2);
            } else {
                System.out.println("One or more teams not found.");
            }
        } else {
            System.out.println("Competition not found.");
        }
    }

    public static void addMatchData(Scanner scan, HashMap<String, Team> teamMap, HashMap<String, Competition> compMap) { // adds match data with scanner
        System.out.print("Enter the name of the competition: ");
        String compName = scan.nextLine();

        if (!compMap.containsKey(compName)) {
            System.out.println("Competition not found. Create it first!");
            return;
        }
        
        Competition comp = compMap.get(compName);
        Team[] matchTeams = new Team[4];

        System.out.print("\nRed 1 Team Number: ");
        String num = scan.nextLine();
        teamMap.putIfAbsent(num, new Team(num));
        matchTeams[0] = teamMap.get(num);
        
        System.out.print("\nRed 2 Team Number: ");
        num = scan.nextLine();
        teamMap.putIfAbsent(num, new Team(num));
        matchTeams[1] = teamMap.get(num);
        
        System.out.print("\nBlue 1 Team Number: ");
        num = scan.nextLine();
        teamMap.putIfAbsent(num, new Team(num));
        matchTeams[2] = teamMap.get(num);
        
        System.out.print("\nBlue 2 Team Number: ");
        num = scan.nextLine();
        teamMap.putIfAbsent(num, new Team(num));
        matchTeams[3] = teamMap.get(num);

        System.out.print("Enter Red Alliance Score: ");
        int redScore = scan.nextInt();
        
        System.out.print("Enter Blue Alliance Score: ");
        int blueScore = scan.nextInt();
        
        System.out.print("Was Red Autonomous Win Point (AWP) achieved? (true/false): ");
        boolean redAwp = scan.nextBoolean();
        
        System.out.print("Was Blue Autonomous Win Point (AWP) achieved? (true/false): ");
        boolean blueAwp = scan.nextBoolean();
        scan.nextLine();

        Match newMatch = new Match(matchTeams[0], matchTeams[1], matchTeams[2], matchTeams[3], redScore, blueScore, redAwp, blueAwp);
        comp.getMatchList().add(newMatch);

        System.out.println("Match recorded successfully!");
    }

    public static void viewCompetitionRankings(Scanner scan, HashMap<String, Competition> compMap) { // prints rankings out by asking for comp name with scanner
        System.out.print("Enter the name of the competition: ");
        String compName = scan.nextLine();

        if (compMap.containsKey(compName)) {
            Competition comp = compMap.get(compName);
            comp.getRankings();
        } else {
            System.out.println("Competition not found.");
        }
    }

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        HashMap<String, Team> teamMap = new HashMap<>();
        HashMap<String, Competition> compMap = new HashMap<>();

        System.out.println("Welcome to VEX Stats Analysis!");

        while (true) {
            System.out.println("\n1: Create New Competition | 2: View Team Stats | 3: Predict Match Outcome | 4: Add Match Data | 5: View Competition Rankings | 6: Exit");
            System.out.print("Enter your choice: ");

            int choice = scan.nextInt();
            scan.nextLine();

            switch (choice) {
                case 1:
                    createNewCompetition(scan, compMap);
                    break;
                case 2:
                    viewTeamStats(scan, teamMap, compMap);
                    break;
                case 3:
                    predictMatchOutcome(scan, teamMap, compMap);
                    break;
                case 4:
                    addMatchData(scan, teamMap, compMap);
                    break;
                case 5:
                    viewCompetitionRankings(scan, compMap);
                    break;
                case 6:
                    System.out.println("Bye bro! Good luck :)");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}