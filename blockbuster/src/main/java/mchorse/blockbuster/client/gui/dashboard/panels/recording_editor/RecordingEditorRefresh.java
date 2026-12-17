package mchorse.blockbuster.client.gui.dashboard.panels.recording_editor;

import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.recording.data.Record;

public class RecordingEditorRefresh
{
    public static IRecordingEditorRefresher handler;

    private RecordingEditorRefresh()
    {}

    public static void install()
    {
        if (!(handler instanceof PanelRefresher))
        {
            handler = new PanelRefresher();
        }
    }

    public static void selectRecord(Record record)
    {
        if (handler != null)
        {
            handler.selectRecord(record);
        }
    }

    public static void reselectRecord(Record record)
    {
        if (handler != null)
        {
            handler.reselectRecord(record);
        }
    }

    public interface IRecordingEditorRefresher
    {
        void selectRecord(Record record);

        void reselectRecord(Record record);
    }

    public static class PanelRefresher implements IRecordingEditorRefresher
    {
        @Override
        public void selectRecord(Record record)
        {
            GuiRecordingEditorPanel panel = panel();

            if (panel != null)
            {
                panel.selectRecord(record);
            }
        }

        @Override
        public void reselectRecord(Record record)
        {
            GuiRecordingEditorPanel panel = panel();

            if (panel != null)
            {
                panel.reselectRecord(record);
            }
        }

        private static GuiRecordingEditorPanel panel()
        {
            return BlockbusterClient.panels == null ? null : BlockbusterClient.panels.recordingEditorPanel;
        }
    }
}
