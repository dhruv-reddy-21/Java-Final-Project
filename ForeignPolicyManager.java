class Country {
    public String name;
    public int animosityScale; // 1-10, 1 being the most friendly, 10 being the most hostile

    public Country(String name, int animosityScale) {
        this.name = name;
        this.animosityScale = animosityScale;
    } // constructor for Country
    }
    // constructor for Country
}

public class ForeignPolicyManager {
    // constructor for ForeignPolicyManager

    // You would have an array, each array would be one country,
    Country[] countries;

    public ForeignPolicyManager(Country[] countries) {
        this.countries = countries;
        mergeSortRecursive(0, countries.length - 1);
    } // constructor for ForeignPolicyManager

    private void mergeSortRecursive(int left, int right) {
                // recursive merge sort for countries
            // recursive merge sort for countries
        if (left >= right)
            return;
        int mid = (left + right) / 2;
        mergeSortRecursive(left, mid);
        mergeSortRecursive(mid + 1, right);
        merge(left, mid, right);
    }

    private void merge(int left, int mid, int right) {
                // merges two sorted halves of countries
            // merges two sorted halves of countries
        int n1 = mid - left + 1;
        int n2 = right - mid;
        Country[] L = new Country[n1];
        Country[] R = new Country[n2];
        for (int i = 0; i < n1; i++)
            L[i] = countries[left + i];
        for (int j = 0; j < n2; j++)
            R[j] = countries[mid + 1 + j];
        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            if (L[i].animosityScale <= R[j].animosityScale) {
                countries[k++] = L[i++];
            } else {
                countries[k++] = R[j++];
            }
        }
        while (i < n1)
            countries[k++] = L[i++];
        while (j < n2)
            countries[k++] = R[j++];
    }

    public int countFriends() {
                // counts number of friends in countries
            // counts number of friends in countries
        int count = 0;
        for (int i = 0; i < countries.length; i++) {
            if (countries[i].animosityScale < 3) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    public int countEnemies() {
                // counts number of enemies in countries
            // counts number of enemies in countries
        int count = 0;
        for (int i = countries.length - 1; i >= 0; i--) { 
            if (countries[i].animosityScale > 7) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }
    public void destroyEnemy() {
            // removes the most hostile enemy and reduces GDP
        if (countEnemies() > 1) { // Making sure an enemy exists.
            // Subtract 1% from static GDP
            Economy.gdp = Economy.gdp * 0.99; // It takes money to destroy an enemy, and it hurts the economy.
            // Remove the most hostile enemy (highest animosityScale)
            // Since array is sorted, last element is the most hostile
            int n = countries.length; // Current number of countries
            Country[] newCountries = new Country[n - 1]; // Less countries since the enemy is destroyed
            for (int i = 0; i < n - 1; i++) {
                newCountries[i] = countries[i];
            } // reevaluating country list
            for (int i = 0; i < n - 1; i++) {
                newCountries[i] = countries[i];
            }
            countries = newCountries;
        }
    }
    public String endGame() {
        // The end goal of Foreign Policy is to have more friends than enemies, while preserving the economy.
        // The reason endGame is in foreign policy is because foreign policy is kinda a level after economy.
        int friends = countFriends(); // number of friends
        int enemies = countEnemies(); // number of enemies
        boolean inflationDown = Economy.inflation < Economy.startingInflation; // inflation target
        boolean unemploymentDown = Economy.unemployment < Economy.startingUnemployment; // unemployment target
        if (friends > enemies && inflationDown && unemploymentDown) {
            return "You win! You have more friends than enemies, and you brought down both inflation and unemployment."; // win if all targets met
        } else if (enemies > friends || !(inflationDown && unemploymentDown)) {
            return "You lose! You have more enemies than friends, and inflation or unemployment is too high."; // lose if any target missed
        } else {
            return "Your standing is neither better nor worse than it was at the start of the game."; // neutral outcome
        }
    }
}
