package com.stream.allocation.model;

import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * The master "users" table - every submitted student ends up here
 * regardless of which stream/management-quota they land in.
 */
@EqualsAndHashCode(callSuper = true)
@Document(collection = "users")
public class Student extends StudentBase {
}
