import tensorflow as tf 
import numpy as np

filename_decoder = '/home/june8/miniconda3/envs/beesbook/pipeline_models/decoder_2019_keras3.h5'
filename_localizer = '/home/june8/miniconda3/envs/beesbook/pipeline_models/localizer_2019_keras3.h5'

tflite_decoder_path = '../models/tflite_model_decoder.tflite'
tflite_localizer_path = '../models/tflite_model_localizer.tflite'

keras_model_decoder = tf.keras.models.load_model(filename_decoder)
keras_model_localizer = tf.keras.models.load_model(filename_localizer)

tflite_decoder = tf.lite.Interpreter(tflite_decoder_path)
tflite_localizer = tf.lite.Interpreter(tflite_localizer_path)



def convert():

    tflite_decoder = tf.lite.TFLiteConverter.from_keras_model(keras_model_decoder).convert()
    tflite_localizer = tf.lite.TFLiteConverter.from_keras_model(keras_model_localizer).convert()

    with open(tflite_decoder_path,'wb') as f:
        f.write(tflite_decoder)
        f.close()


    with open(tflite_localizer_path,'wb') as f:
        f.write(tflite_localizer)
        f.close()


def interpreter():
    interpreter = tf.lite.Interpreter(model_path=tflite_localizer_path)
    interpreter.allocate_tensors()

    input_details = interpreter.get_input_details()
    output_details = interpreter.get_output_details()


    print("Inputs:")
    for d in input_details:
        print(f"  name: {d['name']}, index: {d['index']}, shape: {d['shape']}, dtype: {d['dtype']}, quant: {d.get('quantization')}")
    print("Outputs:")
    for d in output_details:
        print(f"  name: {d['name']}, index: {d['index']}, shape: {d['shape']}, dtype: {d['dtype']}, quant: {d.get('quantization')}")


    # keras_interpreter = tf.keras.Interpreter(keras_model_decoder)
    # keras_interpreter.allocate_tensors()

    # keras_input_details = interpreter.get_input_details()
    # keras_output_details = interpreter.get_output_details()

    # print("Inputs:")
    # for d in keras_input_details:
    #     print(f"  name: {d['name']}, index: {d['index']}, shape: {d['shape']}, dtype: {d['dtype']}, quant: {d.get('quantization')}")
    # print("Outputs:")
    # for d in keras_output_details:
    #     print(f"  name: {d['name']}, index: {d['index']}, shape: {d['shape']}, dtype: {d['dtype']}, quant: {d.get('quantization')}")

    import numpy as np
import tensorflow as tf

def _get_tflite_interpreter(tflite_model):
    if isinstance(tflite_model, str):
        interpreter = tf.lite.Interpreter(model_path=tflite_model)
    elif isinstance(tflite_model, tf.lite.Interpreter):
        interpreter = tflite_model
    else:
        raise ValueError("tflite_model muss ein Pfad (str) oder ein tf.lite.Interpreter sein.")
    interpreter.allocate_tensors()
    return interpreter

def _quantize_input(input_data, input_details):
    dtype = input_details['dtype']
    if np.issubdtype(dtype, np.floating):
        return input_data.astype(dtype)
    scale, zero_point = input_details.get('quantization', (1.0, 0))
    q = np.round(input_data / scale + zero_point).astype(dtype)
    q = np.clip(q, np.iinfo(dtype).min, np.iinfo(dtype).max)
    return q

def _dequantize_output(output_data, output_details):
    dtype = output_details['dtype']
    if np.issubdtype(dtype, np.floating):
        return output_data.astype(np.float32)
    scale, zero_point = output_details.get('quantization', (1.0, 0))
    return (output_data.astype(np.float32) - zero_point) * scale

def _run_tflite_on_sample(interpreter, sample):
    input_details = interpreter.get_input_details()
    output_details = interpreter.get_output_details()

    if len(input_details) == 1:
        q_input = _quantize_input(np.expand_dims(sample, 0).astype(np.float32), input_details[0])
        interpreter.set_tensor(input_details[0]['index'], q_input)
    else:
        for i, in_det in enumerate(input_details):
            q_input = _quantize_input(np.expand_dims(sample[i], 0).astype(np.float32), in_det)
            interpreter.set_tensor(in_det['index'], q_input)

    interpreter.invoke()
    outputs = []
    for out_det in output_details:
        out = interpreter.get_tensor(out_det['index'])
        outputs.append(_dequantize_output(out, out_det))
    return outputs if len(outputs) > 1 else outputs[0]

def compare_keras_tflite_random(keras_model, tflite_model, n=100, atol=1e-5, rtol=1e-5, verbose=True, min_size=32):
    """
    Vergleicht Keras- und TFLite-Modell mit zufälligen Testdaten.
    - min_size: Minimale Höhe/Breite für ConvNets, um negative Dimensionen zu vermeiden.
    """
    interpreter = _get_tflite_interpreter(tflite_model)

    # Eingabeformen vom Keras-Modell
    input_shapes = []
    if isinstance(keras_model.input_shape, list):
        for s in keras_model.input_shape:
            input_shapes.append(tuple(dim if dim is not None else 1 for dim in s[1:]))
    else:
        input_shapes.append(tuple(dim if dim is not None else 1 for dim in keras_model.input_shape[1:]))

    # Zufällige Testdaten generieren
    X = []
    for shape in input_shapes:
        if len(shape) >= 2:
            # Höhe und Breite mindestens min_size
            H, W = max(shape[0], min_size), max(shape[1], min_size)
            C = shape[2] if len(shape) > 2 else 1
            arr = np.random.randn(n, H, W, C).astype(np.float32)
        else:
            arr = np.random.randn(n, *shape).astype(np.float32)
        X.append(arr)

    if len(X) == 1:
        X = X[0]

    results = {'n_tested': n, 'per_sample': []}
    total_close = 0
    max_abs_overall = 0.0
    mean_abs_list = []

    for i in range(n):
        sample = X[i] if len(input_shapes) == 1 else [arr[i] for arr in X]
        keras_in = np.expand_dims(sample, 0) if len(input_shapes) == 1 else [np.expand_dims(a, 0) for a in sample]
        keras_pred = keras_model.predict(keras_in, verbose=0)

        keras_outputs = keras_pred if isinstance(keras_pred, (list, tuple)) else [keras_pred]
        keras_outputs = [np.array(o)[0] for o in keras_outputs]

        tflite_out = _run_tflite_on_sample(interpreter, sample)
        tflite_outputs = tflite_out if isinstance(tflite_out, (list, tuple)) else [tflite_out]
        tflite_outputs = [np.array(o)[0] for o in tflite_outputs]

        all_close = True
        diffs = []
        sample_max_abs = 0.0

        for ka, tf_out in zip(keras_outputs, tflite_outputs):
            abs_diff = np.abs(ka - tf_out)
            max_abs = float(np.max(abs_diff))
            mean_abs = float(np.mean(abs_diff))
            close = np.allclose(ka, tf_out, atol=atol, rtol=rtol)
            all_close &= close
            sample_max_abs = max(sample_max_abs, max_abs)
            diffs.append(mean_abs)

        sample_mean_abs = float(np.mean(diffs))
        if all_close:
            total_close += 1
        max_abs_overall = max(max_abs_overall, sample_max_abs)
        mean_abs_list.append(sample_mean_abs)

        results['per_sample'].append({
            'idx': i,
            'all_close': all_close,
            'max_abs_diff': sample_max_abs,
            'mean_abs_diff': sample_mean_abs
        })

        if verbose:
            print(f"Sample {i:03d}: all_close={all_close}, max_abs={sample_max_abs:.3e}, mean_abs={sample_mean_abs:.3e}")

    results['summary'] = {
        'total_close_count': total_close,
        'total_tested': n,
        'percent_close': 100 * total_close / n,
        'max_abs_overall': max_abs_overall,
        'mean_abs_overall': float(np.mean(mean_abs_list))
    }

    if verbose:
        print("\n=== SUMMARY ===")
        print(f"Getestet: {n}")
        print(f"Übereinstimmend (innerhalb Toleranz): {total_close} ({100*total_close/n:.2f}%)")
        print(f"Max abs diff overall: {max_abs_overall:.3e}")
        print(f"Mean abs diff overall: {results['summary']['mean_abs_overall']:.3e}")

    return results

# compare_keras_tflite_random(keras_model_localizer, tflite_localizer_path, n= 10, atol=1e-3, rtol=1e-3)

result = compare_keras_tflite_random(
    keras_model_localizer,
    tflite_localizer_path,
    n=10,       # Anzahl zufälliger Testbeispiele
    atol=1e-3,
    rtol=1e-3,
    verbose=True,
    min_size=32  # sorgt dafür, dass Conv2D nicht negativ wird
)