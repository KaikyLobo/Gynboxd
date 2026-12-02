package br.edu.pucgo.gynboxd.data;

public final class DataError {
    public enum Kind { NETWORK, HTTP, INVALID_DATA }

    public final Kind kind;
    public final int httpStatus;

    public DataError(Kind kind, int httpStatus) {
        this.kind = kind;
        this.httpStatus = httpStatus;
    }
}
