package com.yuval.tashchetz.data;

import androidx.annotation.StringRes;

/**
 * Returns the result of a slow operation (network, database) that runs in the background.
 * The caller does not wait: one of the two methods is called later, when the operation ends.
 *
 * @param <T> the type of the result. Void when there is no result, only success or failure.
 */
public interface RepositoryCallback<T> {

    /** The operation succeeded. For Void the result is null. */
    void onSuccess(T result);

    /**
     * The operation failed.
     *
     * @param messageId a string resource (R.string...) with a message for the user.
     *                  An id and not the text itself, because the data layer and the
     *                  ViewModel do not hold a Context to read strings.xml with.
     */
    void onFailure(@StringRes int messageId);
}
