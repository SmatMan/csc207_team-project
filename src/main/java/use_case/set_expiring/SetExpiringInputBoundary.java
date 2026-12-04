package use_case.set_expiring;

/**
 * Input Boundary for marking or unmarking a pantry ingredient as expiring soon.
 */
public interface SetExpiringInputBoundary {

    /**
     * Executes the set expiring use case.
     * @param setExpiringInputData the input data
     */
    void execute(SetExpiringInputData setExpiringInputData);
}
