package com.stream.allocation.service;

import com.stream.allocation.exception.InvalidSubjectMarksException;
import com.stream.allocation.model.Board;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Board-specific marks rules:
 *  - WBBSE:        exactly 7 subject marks -> percentage = sum(7) / 7
 *  - CBSE / ICSE:  exactly 6 subject marks -> percentage = sum(best 5 of 6) / 5
 */
public final class MarksCalculator {

    private MarksCalculator() {
    }

    public record Result(double totalMarks, Double bestFiveTotal, double percentage) {
    }

    public static void validateCount(Board board, List<Integer> subjectMarks) {
        int required = requiredSubjectCount(board);
        if (subjectMarks == null || subjectMarks.size() != required) {
            throw new InvalidSubjectMarksException(
                    board + " requires exactly " + required + " subject marks, but got "
                            + (subjectMarks == null ? 0 : subjectMarks.size()));
        }
    }

    public static int requiredSubjectCount(Board board) {
        return board == Board.WBBSE ? 7 : 6; // CBSE / ICSE -> 6
    }

    public static Result compute(Board board, List<Integer> subjectMarks) {
        validateCount(board, subjectMarks);

        double total = subjectMarks.stream().mapToInt(Integer::intValue).sum();

        if (board == Board.WBBSE) {
            double percentage = total / 7.0;
            return new Result(total, null, percentage);
        }

        // CBSE / ICSE - best 5 of the 6 entered marks
        List<Integer> sorted = new ArrayList<>(subjectMarks);
        sorted.sort(Comparator.reverseOrder());
        double bestFive = sorted.stream().limit(5).mapToInt(Integer::intValue).sum();
        double percentage = bestFive / 5.0;
        return new Result(total, bestFive, percentage);
    }
}
