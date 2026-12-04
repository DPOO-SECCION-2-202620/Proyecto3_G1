package InterfazGrafica.graficas;

import java.time.LocalDate;

import DeportesConjunto_Competencias.Equipo;
import DeportesIndividuales.DisciplinaIndividual;
import NucleoSistema.TipoCompetencia;
import TorneosInternos.EstadoTorneo;
import Usuarios.Socio;

// Guarda los filtros elegidos en el panel de gráficas para pasarlos a cada gráfica.
public class FiltroGrafica {

	private Equipo equipo;
	private Socio socio;
	private DisciplinaIndividual disciplina;
	private TipoCompetencia competencia;
	private LocalDate desde;
	private int semanas;
	private boolean porEquipo;
	private String estadistica;
	private ModoBarras modoBarras;
	private EstadoTorneo estadoTorneo;

	public FiltroGrafica() {
		this.competencia = TipoCompetencia.TODAS;
		this.desde = LocalDate.now().minusDays(4);
		this.semanas = 8;
		this.porEquipo = true;
		this.modoBarras = ModoBarras.ESTADISTICA_JUGADORES;
	}

	public Equipo getEquipo() {
		return equipo;
	}

	public void setEquipo(Equipo equipo) {
		this.equipo = equipo;
	}

	public Socio getSocio() {
		return socio;
	}

	public void setSocio(Socio socio) {
		this.socio = socio;
	}

	public DisciplinaIndividual getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(DisciplinaIndividual disciplina) {
		this.disciplina = disciplina;
	}

	public TipoCompetencia getCompetencia() {
		return competencia;
	}

	public void setCompetencia(TipoCompetencia competencia) {
		this.competencia = competencia;
	}

	public LocalDate getDesde() {
		return desde;
	}

	public void setDesde(LocalDate desde) {
		this.desde = desde;
	}

	public int getSemanas() {
		return semanas;
	}

	public void setSemanas(int semanas) {
		this.semanas = semanas;
	}

	public boolean isPorEquipo() {
		return porEquipo;
	}

	public void setPorEquipo(boolean porEquipo) {
		this.porEquipo = porEquipo;
	}

	public String getEstadistica() {
		return estadistica;
	}

	public void setEstadistica(String estadistica) {
		this.estadistica = estadistica;
	}

	public ModoBarras getModoBarras() {
		return modoBarras;
	}

	public void setModoBarras(ModoBarras modoBarras) {
		this.modoBarras = modoBarras;
	}

	public EstadoTorneo getEstadoTorneo() {
		return estadoTorneo;
	}

	public void setEstadoTorneo(EstadoTorneo estadoTorneo) {
		this.estadoTorneo = estadoTorneo;
	}
}
