package com.empleaconecta.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Objects;

/**
 * DTO utilizado para recibir los datos necesarios cuando un candidato aplica a
 * una oferta. Este objeto viaja desde el frontend hacia la API REST en
 * ApplicationController. Contiene únicamente la información estrictamente
 * necesaria para crear una Application: -
 *  ID de la oferta - Carta de presentación opcional 
 * - URL del CV si el candidato adjunta uno
 */
public class ApplicationRequest {

	// ID de la oferta a la que desea postularse. Es obligatorio.
	@NotNull(message = "Offer ID is required")
	private Long offerId;

	// Carta de presentación opcional ingresada por el candidato.
	private String coverLetter;

	// URL opcional con el CV previamente subido.
	private String cvUrl;

	/**
	 * Constructor vacío
	 */
	public ApplicationRequest() {
	}

	/**
	 * Constructor completo para crear el DTO manualmente si fuera necesario.
	 */
	public ApplicationRequest(Long offerId, String coverLetter, String cvUrl) {
		this.offerId = offerId;
		this.coverLetter = coverLetter;
		this.cvUrl = cvUrl;
	}

	// Getters y setters estándar

	public Long getOfferId() {
		return offerId;
	}

	public void setOfferId(Long offerId) {
		this.offerId = offerId;
	}

	public String getCoverLetter() {
		return coverLetter;
	}

	public void setCoverLetter(String coverLetter) {
		this.coverLetter = coverLetter;
	}

	public String getCvUrl() {
		return cvUrl;
	}

	public void setCvUrl(String cvUrl) {
		this.cvUrl = cvUrl;
	}

	/**
	 * Compara dos ApplicationRequest para determinar si son iguales teniendo en
	 * cuenta todos los atributos del DTO.
	 */
	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		ApplicationRequest that = (ApplicationRequest) o;
		return Objects.equals(offerId, that.offerId) && Objects.equals(coverLetter, that.coverLetter)
				&& Objects.equals(cvUrl, that.cvUrl);
	}

	/**
	 * Genera un hash único según los atributos del DTO.
	 */
	@Override
	public int hashCode() {
		return Objects.hash(offerId, coverLetter, cvUrl);
	}

	/**
	 * Representación legible del DTO, útil para logs y debugging.
	 */

	@Override
	public String toString() {
		return "ApplicationRequest{" + "offerId=" + offerId + ", coverLetter='" + coverLetter + '\'' + ", cvUrl='"
				+ cvUrl + '\'' + '}';
	}
}
