import java.util.*;

public class Board {
    private final int[][] solution = new int[9][9];
    private final int[][] initial = new int[9][9];
    private final Random random = new Random();

    public Board(int blanks) {
        solve(solution, true);
        for (int r = 0; r < 9; r++)
            initial[r] = solution[r].clone();
        List<Integer> cells = new ArrayList<>();
        for (int i = 0; i < 81; i++)
            cells.add(i);
        Collections.shuffle(cells, random);
        int removed = 0;
        for (int i : cells) {
            if (removed >= blanks)
                break;
            int r = i / 9, c = i % 9, old = initial[r][c];
            initial[r][c] = 0;
            if (count(initial, 2) == 1)
                removed++;
            else
                initial[r][c] = old;
        }
    }

    public int initial(int r, int c) {
        return initial[r][c];
    }

    public int answer(int r, int c) {
        return solution[r][c];
    }

    public static boolean allowed(int[][] a, int r, int c, int n) {
        for (int i = 0; i < 9; i++)
            if ((i != c && a[r][i] == n) || (i != r && a[i][c] == n))
                return false;
        for (int i = r / 3 * 3; i < r / 3 * 3 + 3; i++)
            for (int j = c / 3 * 3; j < c / 3 * 3 + 3; j++)
                if ((i != r || j != c) && a[i][j] == n)
                    return false;
        return true;
    }

    private boolean solve(int[][] a, boolean shuffle) {
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (a[r][c] == 0) {
                    List<Integer> nums = new ArrayList<>();
                    for (int n = 1; n <= 9; n++)
                        nums.add(n);
                    if (shuffle)
                        Collections.shuffle(nums, random);
                    for (int n : nums)
                        if (allowed(a, r, c, n)) {
                            a[r][c] = n;
                            if (solve(a, shuffle))
                                return true;
                            a[r][c] = 0;
                        }
                    return false;
                }
        return true;
    }

    private int count(int[][] a, int limit) {
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (a[r][c] == 0) {
                    int total = 0;
                    for (int n = 1; n <= 9; n++)
                        if (allowed(a, r, c, n)) {
                            a[r][c] = n;
                            total += count(a, limit - total);
                            a[r][c] = 0;
                            if (total >= limit)
                                return total;
                        }
                    return total;
                }
        return 1;
    }
}
