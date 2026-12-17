package mchorse.mclib.utils.undo;

public interface IUndo <T>
{
    /**
     * Mark undo as unmergable
     */
    public IUndo<T> noMerging();

    public boolean isMergeable(IUndo<T> undo);

    /**
     * Merge the data with given undo
     */
    public void merge(IUndo<T> undo);

    /**
     * Undo changes made to given context
     */
    public void undo(T context);

    /**
     * Redo changes made to given context
     */
    public void redo(T context);
}
