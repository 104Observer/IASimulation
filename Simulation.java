import java.util.Scanner;

public class Simulation {

    public static final double MULTIPLIER = 4.2382578D * Math.pow(10, -8) * 0.00011415525D;
                                //relative chance / chance for a square meter to fire a year, years to hours

    public static double getChance(double x) {
        return (-2.66462D * Math.pow(10, -8) * Math.pow(x,5) + 0.00000712498D * Math.pow(x, 4) + -0.000663186D * Math.pow(x,3) + 0.0239531D * Math.pow(x,2) + -0.22997D * x + 0.361477D) * MULTIPLIER;
    }
    public static void main(String[] args) {
        //getting values
        Scanner scanny = new Scanner(System.in);

        System.out.print("Enter Land Scale: ");
        final int LANDSCALE = scanny.nextInt();
        System.out.print("Enter Regrowth Chance per Year: ");
        final double TREEREG = scanny.nextDouble();
        System.out.print("Enter Underbrush Regrowth Chance per Year: ");
        final double UNDERREG = scanny.nextDouble();
        System.out.print("Enter Fire Spread Distance per Hour (Meters): ");
        final int DIST = scanny.nextInt();
        System.out.print("Enter Tree Survival Chance: ");
        final double SURVIVE = scanny.nextDouble();
        System.out.print("Enter Fire Chance Multiplier: ");
        final int MULT = scanny.nextInt();
        System.out.print("Enter Relative Humidity Level: ");
        final double HUMID = scanny.nextDouble();
        System.out.print("Enter Simulation Length in Years: ");
        final int TIME = (int) Math.round(scanny.nextDouble() * 8760);

        final double FIRECHANCE = getChance(HUMID) * MULT;

        final double DISSIPATE = 0.01D;

        final double NATDEATH = 7.6103500D * Math.pow(10,-7);

        //sets up the starting position
        byte[][] forest = new byte[LANDSCALE][LANDSCALE];
        //-2 is tree fire
        //-1 is shrub fire
        // 0 is nothing / burnt
        // 1 is underbrush
        // 2 is tree

        boolean[][] willFlame = new boolean[LANDSCALE][LANDSCALE];

        boolean dontEnd = true;

        scanny.nextLine();

        while (dontEnd == true) {
            
            System.out.println("\nSetting up initial condition...");

            int startingCoverage = 0;
            for (int i = 0; i < forest.length; i++) {
                for (int u = 0; u < forest[0].length; u++) {
                    if (i % 4 == 0 && u % 3 == 0) {
                        forest[i][u] = 2;
                        startingCoverage++;
                    } else if (Math.random() < 0.3) { //!!!!!
                        forest[i][u] = 1;
                    } else {
                        forest[i][u] = 0;
                    }
                }
            }

            for (int i = 0; i < willFlame.length; i++) {
                for (int u = 0; u < willFlame[0].length; u++) {
                    willFlame[i][u] = false;
                }
            }

            System.out.println("Initial condition set up");

            int totalFiresStarted = 0;
            int totalTreesDied = 0;
            int totalTreesSurvived = 0; //burnt but survived
            int totalTilesBurnt = 0;
            int totalTreesGrown = 0;
            int totalUnderbrushGrown = 0;
            int totalNatDeath = 0;

            System.out.println("Commencing simulation...");

            boolean fireHasStarted = false;
            int fireCount = 0;
            int currentHour = 0;
            while (currentHour != TIME + 1) {
                for (int i = 0; i < forest.length; i++) {
                    for (int u = 0; u < forest[0].length; u++) {
                        if (forest[i][u] == -1 || forest[i][u] == -2) {
                            fireCount++;
                            for (int x = -DIST; x <= DIST; x++) {
                                for (int y = -DIST; y <= DIST; y++) {
                                    if (i+x < LANDSCALE && i+x > 0 && u+y < LANDSCALE && u+y > 0) {
                                        if (forest[i+x][u+y] == 1) {
                                            forest[i+x][u+y] = -1;
                                            willFlame[i+x][u+y] = true;
                                            totalTilesBurnt++;
                                        } else if (forest[i+x][u+y] == 2) {
                                            forest[i+x][u+y] = -2;
                                            willFlame[i+x][u+y] = true;
                                            totalTilesBurnt++;
                                        }
                                    }
                                }
                            }
                            if (Math.random() < DISSIPATE) {
                                if (forest[i][u] == -1) {
                                    forest[i][u] = 0;
                                } else {
                                    if (Math.random() < SURVIVE) {
                                        forest[i][u] = 2;
                                        totalTreesSurvived++;
                                    } else {
                                        forest[i][u] = 0;
                                        totalTreesDied++;
                                    }
                                }
                            }
                        } else if (forest[i][u] == 1) {
                            if (Math.random() < FIRECHANCE) {
                                forest[i][u] = -1;
                                totalFiresStarted++;
                                fireHasStarted = true;
                            }
                        } else if (forest[i][u] == 2) {
                            if (Math.random() < FIRECHANCE) {
                                forest[i][u] = -2;
                                totalFiresStarted++;
                                fireHasStarted = true;
                            }
                            if (Math.random() < NATDEATH) {
                                forest[i][u] = 0;
                                totalNatDeath++;
                            }
                        } else if (forest[i][u] == 0) {
                            if (Math.random() < UNDERREG / 8760) {
                                forest[i][u] = 1;
                                totalUnderbrushGrown++;
                            }
                            if (Math.random() < TREEREG / 8760) {
                                boolean nuhUh = false;
                                for (int x = -1; x <= 1; x++) {
                                    for (int y = -1; y <= 1; y++) {
                                        if (i+x < LANDSCALE && i+x > 0 && u+y < LANDSCALE && u+y > 0) {
                                            if (forest[i+x][u+y] == 2) {
                                                nuhUh = true;
                                            }
                                        }
                                    }
                                }
                                if (!nuhUh) {
                                    forest[i][u] = 2;
                                    totalTreesGrown++;
                                }
                            }
                        }
                    }
                }
                for (int i = 0; i < willFlame.length; i++) {
                    for (int u = 0; u < willFlame[0].length; u++) {
                        if (willFlame[i][u]) {
                            forest[i][u] = (byte) (-1 * forest[i][u]);
                        }
                        willFlame[i][u] = false;
                    }
                }
                
                if (currentHour % 24 == 0) {
                    if (fireHasStarted) {
                        System.out.println("Day " + (currentHour / 24) + " complete. A fire started this day. " + fireCount + " total square meters on fire.");
                    } else {
                        System.out.println("Day " + (currentHour / 24) + " complete. " + fireCount + " total square meters on fire.");
                    }
                    fireHasStarted = false;
                }
                fireCount = 0;
                currentHour++;
            }

            System.out.println("Simulation ended");

            System.out.println("\nSettings:\n");
            System.out.println("Land Scale: " + LANDSCALE);
            System.out.println("Tree Regrowth Chance per Year: " + TREEREG);
            System.out.println("Underbrush Regrowth Chance per Year: " + UNDERREG);
            System.out.println("Fire Spread Distance per Hour (Meters): " + DIST);
            System.out.println("Tree Survival Chance: " + SURVIVE);
            System.out.println("Relative Humidity Level: " + HUMID);
            System.out.println("Simulation Length in Years: " + TIME / 8760f);

            System.out.println("\nStats:\n");
            System.out.println(totalFiresStarted + " fires started");
            System.out.println(totalTreesDied + " trees died from fires");
            System.out.println(totalTreesSurvived + " were burnt but survived");
            System.out.println(totalTilesBurnt + " square meters were burnt");
            System.out.println(totalTreesGrown + " trees grew");
            System.out.println(totalUnderbrushGrown + " square meters of underbrush grew");
            System.out.println(totalNatDeath + " trees died naturally");

            int endingCoverage = 0;
            for (int i = 0; i < forest.length; i++) {
                for (int u = 0; u < forest[0].length; u++) {
                    if (forest[i][u] == 2) {
                        endingCoverage++;
                    }
                }
            }

            System.out.println("There were " + startingCoverage + " trees at the beginning of the simulation and " + endingCoverage + " trees at the end of the simulation");
            if (endingCoverage < startingCoverage) {
                System.out.println("This resulted in a loss of " + ((startingCoverage - endingCoverage) / ((float) startingCoverage) * 100) + "% of the forest");
            } else {
                System.out.println("This resulted in a gain of " + ((endingCoverage - startingCoverage) / ((float) startingCoverage) * 100) + "% of the forest");
            }

            System.out.println("\nPress enter to run again or type X to exit");
            switch (scanny.nextLine()) {
                case "":
                    dontEnd = true;
                    break;
                default:
                    dontEnd = false;
                    System.out.println("Shutting down program...");
                    break;
            }
        }

        scanny.close();
        System.out.println("Program shut down");
    }
}
