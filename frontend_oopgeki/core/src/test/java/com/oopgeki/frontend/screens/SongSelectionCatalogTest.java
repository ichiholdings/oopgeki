package com.oopgeki.frontend.screens;

import com.oopgeki.frontend.chart.Chart;
import com.oopgeki.frontend.chart.ChartLibrary;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SongSelectionCatalogTest {

    @Test
    void emptyOrNullLibraryProducesEmptySongList() {
        assertTrue(SongSelectionScreen.buildSongEntries(null).isEmpty());
        assertTrue(SongSelectionScreen.buildSongEntries(new ChartLibrary()).isEmpty());
    }

    @Test
    void groupsChartsWithSameTitleAndPreservesDifficultiesAndAudio() {
        ChartLibrary library = new ChartLibrary();
        Chart easy = chart("Test Chart", "EASY", "audio/test.wav");
        Chart normal = chart("test chart", "NORMAL", "audio/test.wav");
        Chart other = chart("Second Song", "HARD", "audio/second.ogg");

        library.charts.add(other);
        library.charts.add(easy);
        library.charts.add(normal);

        List<SongSelectionScreen.SongEntry> entries = SongSelectionScreen.buildSongEntries(library);
        assertEquals(2, entries.size());

        SongSelectionScreen.SongEntry first = entries.get(0);
        assertEquals("Second Song", first.getTitle());
        assertEquals(1, first.getCharts().size());
        assertEquals("HARD", first.getDifficultyLabel(0));
        assertEquals("audio/second.ogg", first.getPreviewPath());
        assertSame(other, first.getCharts().get(0));

        SongSelectionScreen.SongEntry second = entries.get(1);
        assertEquals("Test Chart", second.getTitle());
        assertEquals(2, second.getCharts().size());
        assertEquals("EASY", second.getDifficultyLabel(0));
        assertEquals("NORMAL", second.getDifficultyLabel(1));
        assertSame(easy, second.getCharts().get(0));
        assertSame(normal, second.getCharts().get(1));
    }

    private static Chart chart(String title, String difficulty, String audio) {
        Chart chart = new Chart();
        chart.title = title;
        chart.difficulty = difficulty;
        chart.audio = audio;
        return chart;
    }
}
