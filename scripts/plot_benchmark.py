import csv
import os
import matplotlib.pyplot as plt

CSV_PATH = "results/benchmark.csv"
OUTPUT_TIME_PNG = "results/grafik_waktu_eksekusi.png"
OUTPUT_COMP_PNG = "results/grafik_perbandingan.png"

SCENARIO_LABELS = {
    "almost_sorted": "Hampir Terurut (Best Case)",
    "random": "Acak (Average Case)",
    "reversed": "Terurut Terbalik (Worst Case)",
}

ALGO_STYLES = {
    "Insertion Sort": {"marker": "o", "linewidth": 2, "color": "#d95f02"},
    "Merge Sort": {"marker": "s", "linewidth": 2, "color": "#1b9e77"},
}


def load_benchmark(path):
    data = {key: {} for key in SCENARIO_LABELS}
    with open(path, mode="r", encoding="utf-8") as f:
        reader = csv.DictReader(f)
        for row in reader:
            scenario = row["scenario"]
            algo = row["algorithm"]
            size = int(row["size"])
            avg_ms = float(row["avg_time_ms"])
            avg_comp = float(row["avg_comparisons"])

            if scenario not in data:
                continue
            if algo not in data[scenario]:
                data[scenario][algo] = {"sizes": [], "ms": [], "comp": []}

            data[scenario][algo]["sizes"].append(size)
            data[scenario][algo]["ms"].append(avg_ms)
            data[scenario][algo]["comp"].append(avg_comp)

    # Pastikan urutan sumbu X dari n kecil ke besar
    for scenario in data:
        for algo in data[scenario]:
            combined = sorted(
                zip(
                    data[scenario][algo]["sizes"],
                    data[scenario][algo]["ms"],
                    data[scenario][algo]["comp"],
                ),
                key=lambda x: x[0],
            )
            data[scenario][algo]["sizes"] = [x[0] for x in combined]
            data[scenario][algo]["ms"] = [x[1] for x in combined]
            data[scenario][algo]["comp"] = [x[2] for x in combined]

    return data


def plot_metric(data, metric_key, y_label, title, output_path):
    fig, axes = plt.subplots(1, 3, figsize=(15, 4.8), sharex=True)

    for ax, (scenario_key, scenario_title) in zip(axes, SCENARIO_LABELS.items()):
        for algo_name, style in ALGO_STYLES.items():
            series = data[scenario_key].get(algo_name)
            if not series:
                continue
            ax.plot(
                series["sizes"],
                series[metric_key],
                label=algo_name,
                marker=style["marker"],
                linewidth=style["linewidth"],
                color=style["color"],
            )

        ax.set_title(scenario_title, fontsize=11, fontweight="bold")
        ax.set_xlabel("Ukuran Data (n)")
        ax.set_ylabel(y_label)
        ax.grid(True, linestyle="--", alpha=0.5)
        ax.legend()

    fig.suptitle(title, fontsize=13, fontweight="bold")
    plt.tight_layout(rect=[0, 0, 1, 0.94])

    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    plt.savefig(output_path, dpi=150)
    print(f"Grafik tersimpan ke: {output_path}")
    plt.show()


def main():
    if not os.path.exists(CSV_PATH):
        print(f"File '{CSV_PATH}' belum ditemukan. Jalankan menu 6 pada program Java terlebih dahulu.")
        return

    data = load_benchmark(CSV_PATH)
    plot_metric(
        data,
        metric_key="ms",
        y_label="Waktu Eksekusi Rata-rata (ms)",
        title="Perbandingan Waktu Eksekusi: Insertion Sort vs Merge Sort",
        output_path=OUTPUT_TIME_PNG,
    )
    plot_metric(
        data,
        metric_key="comp",
        y_label="Jumlah Perbandingan Rata-rata",
        title="Perbandingan Jumlah Operasi Perbandingan: Insertion Sort vs Merge Sort",
        output_path=OUTPUT_COMP_PNG,
    )


if __name__ == "__main__":
    main()